package com.smart.serve.service;

import com.smart.serve.dto.PageResponse;
import com.smart.serve.dto.VoiceModelCreateRequest;
import com.smart.serve.dto.VoiceModelUpdateRequest;
import com.smart.serve.dto.VoiceModelUseRequest;
import com.smart.serve.entity.User;
import com.smart.serve.entity.VoiceModel;
import com.smart.serve.entity.VoiceTask;
import com.smart.serve.mapper.UserMapper;
import com.smart.serve.mapper.VoiceModelMapper;
import com.smart.serve.util.AudioUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
@Slf4j
public class VoiceModelService {

    @Autowired
    private VoiceModelMapper voiceModelMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private VoiceTaskService voiceTaskService;

    @Value("${asset.base-path}")
    private String assetBasePath;

    @Value("${voice.source-file.path}")
    private String sourceFilePath;

    @Value("${voice.model.default-cover-path:default/cover.png}")
    private String defaultCoverPath;

    @Value("${llm.api.base-url}")
    private String llmApiBaseUrl;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 保存克隆声音模型 (适配 RequestParam 调用)
     */
    @Transactional(rollbackFor = Exception.class)
    public VoiceModel saveCloneModel(Long userId, String modelName, String modelDesc, String language, String tags, Boolean isPublic, MultipartFile file) throws IOException {
        log.info("保存克隆模型: user={}, name={}", userId, modelName);
        // 1. 处理文件
        String sha256 = calculateSha256(file);
        // 获取原文件后缀
        String originalFilename = file.getOriginalFilename();
        String extension = ".wav"; // 默认
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String fileName = sha256 + extension;
        Path targetPath = Paths.get(sourceFilePath, fileName);

        // 创建目录并写入磁盘
        Files.createDirectories(targetPath.getParent());
        file.transferTo(targetPath.toFile());

        // 计算音频时长并检查信用点
        int duration = AudioUtil.getDurationSeconds(targetPath.toFile());
        // 检查用户信用点是否足够
        User user = userService.findByUserId(userId);
        if (user != null && user.getCredits() < duration) {
            //不删除，因为可能会删除了别人的，因为这里用的是SHA256命名的
//            try {
//                Files.deleteIfExists(targetPath);
//            } catch (IOException e) {
//                log.error("Failed to delete file after credit check failure", e);
//            }
            throw new RuntimeException("信用点不足，需要 " + duration + " 点，当前剩余 " + user.getCredits() + " 点");
        }

        // 2. 提取音频特征
        String tempPromptPath = extractVoiceClonePrompt(targetPath.toFile());
        String promptFileName = null;
        if (tempPromptPath != null && !tempPromptPath.isEmpty()) {
            promptFileName = sha256 + ".pt";
            Path targetPromptPath = Paths.get(sourceFilePath, promptFileName);
            try {
                // 将生成的 prompt 文件复制到 source 目录下，统一管理
                Files.copy(Paths.get(tempPromptPath), targetPromptPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                log.error("Failed to save prompt file: {} -> {}", tempPromptPath, targetPromptPath, e);
                throw new RuntimeException("Failed to save prompt file: " + e.getMessage());
            }
        }

        // 3. 构建并保存
        VoiceModel model = new VoiceModel();
        model.setUserId(userId);
        model.setModelName(modelName);
        model.setModelDesc(modelDesc);
        model.setSourceType("CLONE");
        model.setLanguage(language);
        model.setCloneRef(fileName);
        model.setPromptFilePath(promptFileName);

        // 设置默认值
        model.setIsPublic(isPublic != null ? isPublic : false);
        model.setTags(tags);
        model.setUseCount(0);

        // 填充作者信息
        fillAuthorInfo(userId, model);

        // 扣除信用点
        if (duration > 0) {
            boolean deductionSuccess = userService.addCredits(userId, -duration, "Create Clone Model: " + modelName);
            if (!deductionSuccess) {
                throw new RuntimeException("扣除信用点失败");
            }
        }

        voiceModelMapper.insert(model);
        return model;
    }

    /**
     * 保存设计声音模型
     */
    @Transactional
    public VoiceModel saveDesignModel(Long userId, VoiceModelCreateRequest request) {
        log.info("保存设计模型: user={}, name={}", userId, request.getModelName());
        VoiceModel model = new VoiceModel();
        model.setUserId(userId);
        model.setModelName(request.getModelName());
        model.setModelDesc(request.getModelDesc());
        model.setSourceType("DESIGN");
        model.setLanguage(request.getLanguage());
        model.setDesignRef(request.getDesignRef());

        // 设置新增字段
        model.setIsPublic(request.getIsPublic() != null ? request.getIsPublic() : false);
        model.setTags(request.getTags());
        model.setCoverFilePath(request.getCoverFilePath());
        model.setUseCount(0);

        // 填充作者信息
        fillAuthorInfo(userId, model);

        voiceModelMapper.insert(model);
        return model;
    }

    private void fillAuthorInfo(Long userId, VoiceModel model) {
        User user = userMapper.findById(userId);
        if (user != null) {
            model.setAuthorName(user.getUsername());
            model.setAuthorAvatar(user.getPicture());
        }
    }

    /**
     * 获取用户声音模型列表
     */
    public PageResponse<VoiceModel> getUserModels(Long userId, Boolean isPublic, int page, int size) {
        int offset = (page - 1) * size;
        List<VoiceModel> list = voiceModelMapper.selectByUserId(userId, isPublic, offset, size);
        int total = voiceModelMapper.countByUserId(userId, isPublic);

        PageResponse<VoiceModel> response = new PageResponse<>();
        response.setItems(list);
        response.setTotal((long) total);
        return response;
    }

    /**
     * 获取所有公开的声音模型
     */
    public PageResponse<VoiceModel> getPublicModels(int page, int size) {
        int offset = (page - 1) * size;
        List<VoiceModel> list = voiceModelMapper.selectPublicModels(offset, size);
        int total = voiceModelMapper.countPublicModels();

        PageResponse<VoiceModel> response = new PageResponse<>();
        response.setItems(list);
        response.setTotal((long) total);
        return response;
    }

    /**
     * 更新声音模型
     */
    @Transactional(rollbackFor = Exception.class)
    public VoiceModel updateModel(Long userId, Long modelId, String modelName, String modelDesc, 
                                 Boolean isPublic, String tags, MultipartFile coverFile) throws IOException {
        log.info("更新模型: user={}, model={}", userId, modelId);
        VoiceModel model = voiceModelMapper.selectById(modelId);
        if (model == null || !model.getUserId().equals(userId)) {
            throw new RuntimeException("模型不存在或无权访问");
        }

        if (modelName != null) model.setModelName(modelName);
        if (modelDesc != null) model.setModelDesc(modelDesc);
        if (isPublic != null) model.setIsPublic(isPublic);
        if (tags != null) model.setTags(tags);
        
        // 处理封面文件上传
        if (coverFile != null && !coverFile.isEmpty()) {
            String sha256 = calculateSha256(coverFile);
            // 获取原文件后缀
            String originalFilename = coverFile.getOriginalFilename();
            String extension = ".jpg"; // 默认
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String relativePath = userId + "/cover/" + sha256 + extension;
            Path targetPath = Paths.get(assetBasePath, relativePath);

            Files.createDirectories(targetPath.getParent());
            coverFile.transferTo(targetPath.toFile());
            
            model.setCoverFilePath(relativePath);
        }

        voiceModelMapper.update(model);
        return model;
    }

    /**
     * 删除声音模型
     */
    public boolean deleteModel(Long userId, Long modelId) {
        log.info("删除模型: user={}, model={}", userId, modelId);
        return voiceModelMapper.deleteByIdAndUserId(modelId, userId) > 0;
    }

    /**
     * 通过 ID 获取模型信息 (不校验用户，用于公开访问)
     */
    public VoiceModel getModelByIdPublic(Long modelId) {
        return voiceModelMapper.selectById(modelId);
    }

    /**
     * 通过 ID 获取模型信息
     */
    public VoiceModel getModelById(Long userId, Long modelId) {
        VoiceModel model = voiceModelMapper.selectById(modelId);
        if (model == null || (!model.getUserId().equals(userId) && !model.getIsPublic())) {
            throw new RuntimeException("模型不存在或无权访问");
        }
        return model;
    }

    /**
     * 获取模型 Prompt 文件绝对路径
     */
    public String getModelPromptAbsPath(Long userId, Long modelId) {
        VoiceModel model = voiceModelMapper.selectById(modelId);
        if (model == null || (!model.getUserId().equals(userId) && !model.getIsPublic())) {
            throw new RuntimeException("模型不存在或无权访问");
        }
        if (model.getPromptFilePath() == null || model.getPromptFilePath().isEmpty()) {
            return null;
        }
        Path path = Paths.get(sourceFilePath, model.getPromptFilePath());
        if (!Files.exists(path)) {
            return null;
        }
        return path.toAbsolutePath().toString();
    }

    /**
     * 获取模型文件路径
     */
    public Path getModelFilePath(Long userId, Long modelId) {
        VoiceModel model = voiceModelMapper.selectById(modelId);
        if (model == null || (!model.getUserId().equals(userId) && !model.getIsPublic())) {
            throw new RuntimeException("模型不存在或无权访问");
        }
        if (!"CLONE".equals(model.getSourceType()) || model.getCloneRef() == null) {
            throw new RuntimeException("该模型不包含音频文件");
        }

        String cloneRef = model.getCloneRef();
        // 兼容性处理：如果包含 "/"，说明是旧的相对路径格式
        if (cloneRef.contains("/")) {
            return Paths.get(assetBasePath, cloneRef);
        } else {
            // 新格式：仅文件名，存放在 sourceFilePath
            return Paths.get(sourceFilePath, cloneRef);
        }
    }

    /**
     * 获取模型封面文件物理路径 (公开访问)
     */
    public Path getModelCoverPath(Long modelId) {
        VoiceModel model = voiceModelMapper.selectById(modelId);
        if (model == null || model.getCoverFilePath() == null || model.getCoverFilePath().isEmpty()) {
            return Paths.get(assetBasePath, defaultCoverPath);
        }
        return Paths.get(assetBasePath, model.getCoverFilePath());
    }

    /**
     * 使用模型生成语音
     */
    @Transactional
    public VoiceTask generateVoiceFromModel(Long userId, VoiceModelUseRequest request) {
        log.info("从模型生成语音: user={}, model={}", userId, request.getModelId());
        VoiceModel model = voiceModelMapper.selectById(request.getModelId());
        if (model == null) {
            throw new RuntimeException("模型不存在");
        }

        // Check permission: owner or public
        if (!model.getUserId().equals(userId) && (model.getIsPublic() == null || !model.getIsPublic())) {
            throw new RuntimeException("无权使用该模型");
        }

        // Fill additional info into request params for logging/record keeping
        request.setSourceType(model.getSourceType());
        if ("CLONE".equals(model.getSourceType())) {
            request.setRefAudioPath(model.getCloneRef());
        }

        return voiceTaskService.createTask(userId, "model-generate", request, 0, model.getId());
    }

    /**
     * 增加模型使用次数
     */
    public void incrementUseCount(Long modelId) {
        voiceModelMapper.incrementUseCount(modelId);
    }

    private String calculateSha256(MultipartFile file) throws IOException {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(file.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private String extractVoiceClonePrompt(File file) {
        try {
            String url = llmApiBaseUrl + "/extract-voice-clone-prompt";
            log.info("Calling external API for voice clone prompt extraction: {}", url);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            FileSystemResource fileResource = new FileSystemResource(file);
            body.add("ref_audio", fileResource);
            body.add("ref_text", "--");
            body.add("use_xvector_only", true);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<java.util.Map> response = restTemplate.postForEntity(url, requestEntity, java.util.Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                java.util.Map<String, Object> respBody = response.getBody();
                Boolean success = (Boolean) respBody.get("success");
                if (Boolean.TRUE.equals(success)) {
                    String promptFilePath = (String) respBody.get("prompt_file_path");
                    log.info("Voice clone prompt extracted successfully: {}", promptFilePath);
                    return promptFilePath;
                } else {
                    String message = (String) respBody.get("message");
                    log.error("Failed to extract voice clone prompt: {}", message);
                    throw new RuntimeException("Failed to extract voice clone prompt: " + message);
                }
            } else {
                log.error("Failed to call external API, status code: {}", response.getStatusCode());
                throw new RuntimeException("Failed to call external API for voice clone prompt extraction");
            }
        } catch (Exception e) {
            log.error("Error during voice clone prompt extraction", e);
            throw new RuntimeException("Error during voice clone prompt extraction: " + e.getMessage());
        }
    }
}
