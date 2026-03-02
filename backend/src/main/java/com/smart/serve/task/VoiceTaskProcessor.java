package com.smart.serve.task;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.smart.serve.dto.SeedVCResponse;
import com.smart.serve.dto.VoiceDesignRequest;
import com.smart.serve.dto.VoiceModelUseRequest;
import com.smart.serve.dto.VoiceResponse;
import com.smart.serve.entity.UserAsset;
import com.smart.serve.entity.VoiceModel;
import com.smart.serve.entity.VoiceTask;
import com.smart.serve.service.UserAssetService;
import com.smart.serve.service.VoiceModelService;
import com.smart.serve.service.VoiceTaskService;
import com.smart.serve.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class VoiceTaskProcessor {
    private static final Logger LOGGER = LoggerFactory.getLogger(VoiceTaskProcessor.class);
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${llm.api.base-url}")
    private String apiBaseUrl;

    @Value("${voice.source-file.path}")
    private String sourceFilePath;

    @Autowired
    private VoiceTaskService voiceTaskService;

    @Autowired
    private UserAssetService userAssetService;

    @Autowired
    private VoiceModelService voiceModelService;

    @Autowired
    private UserService userService;

    @Scheduled(fixedDelay = 5000) // Run every 5 seconds
    public void processTasks() {
        List<VoiceTask> tasks = voiceTaskService.getPendingTasks(5); // Process 5 tasks at a time
        if (tasks.isEmpty()) {
            return;
        }

        LOGGER.info("发现 {} 个待处理的语音任务", tasks.size());

        for (VoiceTask task : tasks) {
            processTask(task);
        }
    }

    private void processTask(VoiceTask task) {
        LOGGER.info("开始处理任务: {}", task.getId());
        // Keep status as PENDING to simplify frontend logic
        // voiceTaskService.updateStatus(task.getId(), "PROCESSING");

        try {
            VoiceResponse response = null;
            if ("voice-design".equals(task.getTaskType())) {
                response = processVoiceDesign(task);
            } else if ("voice-clone".equals(task.getTaskType())) {
                response = processVoiceClone(task);
            } else if ("voice-convert".equals(task.getTaskType())) {
                response = processVoiceConvert(task);
            } else if ("model-generate".equals(task.getTaskType())) {
                response = processModelGenerate(task);
            } else {
                throw new IllegalArgumentException("未知任务类型: " + task.getTaskType());
            }

            if (response != null && response.getAudioPath() != null) {
                String assetName = task.getTaskType() + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
                UserAsset asset = userAssetService.createVoiceAsset(task.getUserId(), response.getAudioPath(), assetName);
                if (asset != null) {
                    // 获取音频时长并计算信用点
                    int creditsUsed = calculateAudioDuration(asset.getAssetPath());
                    voiceTaskService.completeTask(task.getId(), asset.getId(), creditsUsed);

                    // 扣除用户信用点
                    try {
                        com.smart.serve.entity.User user = userService.findByUserId(task.getUserId());
                        if (user != null) {
                            int newCredits = Math.max(0, user.getCredits() - creditsUsed);
                            String reason = "Voice task consumption: " + task.getTaskType() + " (Task ID: " + task.getId() + ")";
                            userService.updateCredits(task.getUserId(), newCredits, reason);
                            LOGGER.info("任务 {} 成功: 扣除用户 {} 信用点 {}, 剩余 {}",
                                task.getId(), task.getUserId(), creditsUsed, newCredits);
                        }
                    } catch (Exception e) {
                        LOGGER.error("任务 {} 完成后扣除用户 {} 信用点失败", task.getId(), task.getUserId(), e);
                    }
                    
                    // Increment model use count
                    if ("model-generate".equals(task.getTaskType()) && task.getModelId() != null) {
                        try {
                            voiceModelService.incrementUseCount(task.getModelId());
                        } catch (Exception e) {
                            LOGGER.error("任务 {} 增加模型使用次数失败", task.getId(), e);
                        }
                    }

                    // Cleanup temp files on success
                    cleanupTempFiles(task);

                    LOGGER.info("任务 {} 处理完成. 资产 ID: {}", task.getId(), asset.getId());
                } else {
                    voiceTaskService.failTask(task.getId(), "保存资产失败");
                    if (task.getRetryCount() >= task.getMaxRetries()) {
                        cleanupTempFiles(task);
                    }
                }
            } else {
                 voiceTaskService.failTask(task.getId(), "LLM 响应无效或缺少音频路径");
                 if (task.getRetryCount() >= task.getMaxRetries()) {
                     cleanupTempFiles(task);
                 }
            }

        } catch (Exception e) {
            LOGGER.error("处理任务 {} 时发生错误", task.getId(), e);
            voiceTaskService.failTask(task.getId(), e.getMessage());
            if (task.getRetryCount() >= task.getMaxRetries()) {
                cleanupTempFiles(task);
            }
        }
    }

    private void cleanupTempFiles(VoiceTask task) {
        // 用户上传的源文件现在是永久保存的，不再在此处清理。
        // 如果将来有其他真正的临时文件需要清理，可以在此添加逻辑。
    }

    private int calculateAudioDuration(String audioPath) {
        try {
            File audioFile = new File(audioPath);
            LOGGER.info("正在计算音频时长: {}", audioPath);
            if (!audioFile.exists()){
                LOGGER.info("音频文件 {} 不存在", audioPath);
                return 0;
            }
            
            // 使用 javax.sound.sampled 获取准确时长
            try (javax.sound.sampled.AudioInputStream audioInputStream = javax.sound.sampled.AudioSystem.getAudioInputStream(audioFile)) {
                javax.sound.sampled.AudioFormat format = audioInputStream.getFormat();
                long frames = audioInputStream.getFrameLength();
                double durationInSeconds = (frames + 0.0) / format.getFrameRate();
                return (int) Math.floor(durationInSeconds);
            }
        } catch (Exception e) {
            LOGGER.error("计算音频时长失败: {}", audioPath, e);
            return 0;
        }
    }

    private VoiceResponse processVoiceDesign(VoiceTask task) throws JsonProcessingException {
        VoiceDesignRequest request = objectMapper.readValue(task.getRequestParams(), VoiceDesignRequest.class);
        String url = apiBaseUrl + "/voice-design";
        LOGGER.info("调用 LLM 服务处理 voice-design 任务 {}", task.getId());
        return restTemplate.postForObject(url, request, VoiceResponse.class);
    }

    private VoiceResponse processVoiceClone(VoiceTask task) throws Exception {
        JsonNode params = objectMapper.readTree(task.getRequestParams());
        
        String refAudioPath = resolveSourcePath(params.get("ref_audio_path").asText());
        String refText = params.has("ref_text") ? params.get("ref_text").asText() : "";
        String targetText = params.get("target_text").asText();
        String language = params.has("language") ? params.get("language").asText() : "Chinese";
        String modelSize = params.has("model_size") ? params.get("model_size").asText() : "0.6B";
        boolean useXvectorOnly = params.has("use_xvector_only") && params.get("use_xvector_only").asBoolean();

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("ref_audio", new FileSystemResource(new File(refAudioPath)));
        
        if (StringUtils.hasText(refText)) {
            useXvectorOnly = false;
            body.add("ref_text", refText);
        } else {
             useXvectorOnly = true;
             body.add("ref_text", "-");
        }
        
        body.add("target_text", targetText);
        body.add("language", language);
        body.add("use_xvector_only", useXvectorOnly);
        body.add("model_size", modelSize);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        String url = apiBaseUrl + "/voice-clone";
        LOGGER.info("调用 LLM 服务处理 voice-clone 任务 {}", task.getId());

        return restTemplate.postForObject(url, requestEntity, VoiceResponse.class);
    }

    private VoiceResponse processModelGenerate(VoiceTask task) throws Exception {
        // 1. 创建并配置 ObjectMapper
        ObjectMapper oMapper = new ObjectMapper();
       // 设置策略：将 JSON 中的下划线自动匹配到 Java 的驼峰属性上
        oMapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

        VoiceModelUseRequest request = oMapper.readValue(task.getRequestParams(), VoiceModelUseRequest.class);
        VoiceModel model = voiceModelService.getModelByIdPublic(task.getModelId());

        if (model == null) {
            throw new IllegalArgumentException("Model not found: " + task.getModelId());
        }

        if ("CLONE".equals(model.getSourceType())) {
            String promptPath = voiceModelService.getModelPromptAbsPath(model.getUserId(), model.getId());

            if (promptPath != null) {
                // New Logic: Use prompt file
                java.util.Map<String, Object> payload = new java.util.HashMap<>();
                payload.put("prompt_file_path", promptPath);
                payload.put("target_text", request.getTargetText());
                payload.put("language", request.getLanguage() != null ? request.getLanguage() : "Auto");

                String url = apiBaseUrl + "/voice-clone-from-prompt";
                LOGGER.info("调用 LLM 服务处理 voice-clone-from-prompt (模型) 任务 {}", task.getId());
                return restTemplate.postForObject(url, payload, VoiceResponse.class);
            } else {
                LOGGER.warn("模型 {} 缺少 prompt 文件，回退到使用音频文件", task.getModelId());
                Path modelPath = voiceModelService.getModelFilePath(model.getUserId(), model.getId());

                MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
                body.add("ref_audio", new FileSystemResource(modelPath.toFile()));
                body.add("ref_text", "---");
                body.add("target_text", request.getTargetText());
                body.add("language", request.getLanguage() != null ? request.getLanguage() : "Chinese");
                body.add("use_xvector_only", true);
                body.add("model_size", "0.6B");

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.MULTIPART_FORM_DATA);

                HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
                String url = apiBaseUrl + "/voice-clone";

                LOGGER.info("调用 LLM 服务处理 voice-clone (模型) 任务 {}", task.getId());
                return restTemplate.postForObject(url, requestEntity, VoiceResponse.class);
            }

        } else if ("DESIGN".equals(model.getSourceType())) {
            VoiceDesignRequest designRequest = new VoiceDesignRequest();
            designRequest.setText(request.getTargetText());
            designRequest.setVoice_description(model.getDesignRef());
            designRequest.setLanguage(request.getLanguage() != null ? request.getLanguage() : "Chinese");

            String url = apiBaseUrl + "/voice-design";
            LOGGER.info("调用 LLM 服务处理 voice-design (模型) 任务 {}", task.getId());
            return restTemplate.postForObject(url, designRequest, VoiceResponse.class);
        } else {
            throw new IllegalArgumentException("未知模型来源类型: " + model.getSourceType());
        }
    }

    private VoiceResponse processVoiceConvert(VoiceTask task) throws Exception {
        JsonNode params = objectMapper.readTree(task.getRequestParams());

        String sourceAudioPath = resolveSourcePath(params.get("source_audio_path").asText());
        String targetAudioPath = resolveSourcePath(params.get("target_audio_path").asText());
        boolean convertStyle = params.has("convert_style") && params.get("convert_style").asBoolean();

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("source_audio", new FileSystemResource(new File(sourceAudioPath)));
        body.add("target_audio", new FileSystemResource(new File(targetAudioPath)));
        body.add("diffusion_steps", 30);
        body.add("length_adjust", 1.0);
        body.add("similarity_cfg_rate", 0.7);
        body.add("convert_style", convertStyle);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        String url = apiBaseUrl + "/seedvc-convert";
        LOGGER.info("调用 LLM 服务处理 voice-convert 任务 {}", task.getId());

        LOGGER.info("请求参数：{}",requestEntity);
        SeedVCResponse seedResponse = restTemplate.postForObject(url, requestEntity, SeedVCResponse.class);
        if (seedResponse != null) {
            VoiceResponse response = new VoiceResponse();
            response.setSuccess(seedResponse.isSuccess());
            response.setAudioPath(seedResponse.getFullAudioPath());
            response.setMessage(seedResponse.getMessage());
            return response;
        }
        return null;
    }

    private void deleteTempFile(String path) {
        if (path != null) {
            File file = new File(path);
            if (file.exists()) {
                if (file.delete()) {
                    LOGGER.info("已删除临时文件: {}", path);
                } else {
                    LOGGER.warn("删除临时文件失败: {}", path);
                }
            }
        }
    }

    private String resolveSourcePath(String pathOrFilename) {
        if (pathOrFilename == null) {
            return null;
        }
        // 如果是绝对路径，直接返回
        File file = new File(pathOrFilename);
        if (file.isAbsolute()) {
            return pathOrFilename;
        }
        // 否则拼接 sourceFilePath
        return new File(sourceFilePath, pathOrFilename).getAbsolutePath();
    }
}
