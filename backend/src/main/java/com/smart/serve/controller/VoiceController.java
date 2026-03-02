package com.smart.serve.controller;

import com.smart.serve.dto.CustomVoiceRequest;
import com.smart.serve.dto.PageResponse;
import com.smart.serve.dto.VoiceDesignRequest;
import com.smart.serve.dto.VoiceResponse;
import com.smart.serve.entity.VoiceTask;
import com.smart.serve.service.UserAssetService;
import com.smart.serve.service.VoiceTaskService;
import com.smart.serve.service.UserService;
import com.smart.serve.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/voice")
public class VoiceController {
    private static final Logger LOGGER = LoggerFactory.getLogger(VoiceController.class);
    private final RestTemplate restTemplate = new RestTemplate();
    
    @Value("${llm.api.base-url}")
    private String apiBaseUrl;

    @Value("${voice.source-file.path}")
    private String sourceFilePath;

    @Autowired
    private UserAssetService userAssetService;
    
    @Autowired
    private VoiceTaskService voiceTaskService;

    @Autowired
    private UserService userService;

    // 语音设计 - 异步
    @PostMapping("/voice-design")
    public ResponseEntity<String> voiceDesign(@RequestBody VoiceDesignRequest request, HttpServletRequest httpRequest) {
        Long userId = UserContext.getUserId(httpRequest);
        if (userId == null) {
            return ResponseEntity.status(401).body("User not logged in");
        }

        // 1. 检查是否有未结束的任务
        if (voiceTaskService.hasActiveTask(userId)) {
            return ResponseEntity.status(400).body("您有正在处理的任务，请稍后再提交");
        }

        // 2. 检查信用点预算
        int requiredCredits = voiceTaskService.calculateRequiredCredits(request.getText());
        com.smart.serve.entity.User user = userService.findByUserId(userId);
        if (user.getCredits() < requiredCredits) {
            return ResponseEntity.status(400).body("信用点不足，预计需要 " + requiredCredits + " 点，当前剩余 " + user.getCredits() + " 点");
        }

        LOGGER.info("{} 提交语音设计任务：{}", userId, request.toString());
        VoiceTask task = voiceTaskService.createTask(userId, "voice-design", request, 0);
        return ResponseEntity.ok(String.valueOf(task.getId()));
    }

    // 语音克隆 - 异步
    @PostMapping("/voice-clone")
    public ResponseEntity<String> voiceClone(
            @RequestParam("ref_audio") MultipartFile refAudio,
            @RequestParam("ref_text") String refText,
            @RequestParam("target_text") String targetText,
            @RequestParam(value = "language", defaultValue = "Chinese") String language,
            @RequestParam(value = "use_xvector_only", defaultValue = "false") boolean useXvectorOnly,
            @RequestParam(value = "model_size", defaultValue = "1.7B") String modelSize,
            HttpServletRequest httpRequest) throws IOException {

        Long userId = UserContext.getUserId(httpRequest);
        if (userId == null) {
             return ResponseEntity.status(401).body("User not logged in");
        }

        // 1. 检查是否有未结束的任务
        if (voiceTaskService.hasActiveTask(userId)) {
            return ResponseEntity.status(400).body("您有正在处理的任务，请稍后再提交");
        }

        // 2. 检查信用点预算
        int requiredCredits = voiceTaskService.calculateRequiredCredits(targetText);
        com.smart.serve.entity.User user = userService.findByUserId(userId);
        if (user.getCredits() < requiredCredits) {
            return ResponseEntity.status(400).body("信用点不足，预计需要 " + requiredCredits + " 点，当前剩余 " + user.getCredits() + " 点");
        }

        // Save file locally with SHA256 name
        String savedFileName = saveFileWithSha256(refAudio);

        Map<String, Object> params = new HashMap<>();
        params.put("ref_audio_path", savedFileName);
        params.put("ref_text", refText);
        params.put("target_text", targetText);
        params.put("language", language);
        params.put("use_xvector_only", useXvectorOnly);
        params.put("model_size", modelSize);

        LOGGER.info("{} 提交语音克隆任务", userId);
        VoiceTask task = voiceTaskService.createTask(userId, "voice-clone", params, 0);

        return ResponseEntity.ok(String.valueOf(task.getId()));
    }

    // 语音转换 - 异步
    @PostMapping("/voice-convert")
    public ResponseEntity<String> voiceConvert(
            @RequestParam("source_audio") MultipartFile sourceAudio,
            @RequestParam("target_audio") MultipartFile targetAudio,
            @RequestParam(value = "convert_style", defaultValue = "false") boolean convertStyle,
            HttpServletRequest httpRequest) throws IOException {

        Long userId = UserContext.getUserId(httpRequest);
        if (userId == null) {
            return ResponseEntity.status(401).body("User not logged in");
        }

        // 1. 检查是否有未结束的任务
        if (voiceTaskService.hasActiveTask(userId)) {
            return ResponseEntity.status(400).body("您有正在处理的任务，请稍后再提交");
        }

        // 2. 检查信用点余额 (仅检查是否 > 0)
        com.smart.serve.entity.User user = userService.findByUserId(userId);
        if (user.getCredits() <= 0) {
            return ResponseEntity.status(400).body("信用点不足，请充值");
        }

        // Save files locally with SHA256 name
        String sourceSavedFileName = saveFileWithSha256(sourceAudio);
        String targetSavedFileName = saveFileWithSha256(targetAudio);

        Map<String, Object> params = new HashMap<>();
        params.put("source_audio_path", sourceSavedFileName);
        params.put("target_audio_path", targetSavedFileName);
        params.put("convert_style", convertStyle);

        LOGGER.info("{} 提交语音转换任务", userId);
        VoiceTask task = voiceTaskService.createTask(userId, "voice-convert", params, 0);

        return ResponseEntity.ok(String.valueOf(task.getId()));
    }
    
    // 查询任务状态
    @GetMapping("/task/{taskId}")
    public ResponseEntity<VoiceTask> getTaskStatus(@PathVariable Long taskId) {
        VoiceTask task = voiceTaskService.getTask(taskId);
        if (task == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(task);
    }

    // 查询任务列表
    @GetMapping("/tasks")
    public ResponseEntity<PageResponse<VoiceTask>> getTasks(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            HttpServletRequest httpRequest) {
        Long userId = UserContext.getUserId(httpRequest);
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        PageResponse<VoiceTask> result = voiceTaskService.getTasks(userId, status, page, size);
        return ResponseEntity.ok(result);
    }

    private String saveFileWithSha256(MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        String sha256;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(bytes);
            sha256 = HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = sha256 + extension;
        File directory = new File(sourceFilePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        File targetFile = new File(directory, fileName);
        if (!targetFile.exists()) {
            try (FileOutputStream fos = new FileOutputStream(targetFile)) {
                fos.write(bytes);
            }
            LOGGER.info("已保存新源文件: {}", targetFile.getAbsolutePath());
        } else {
            LOGGER.info("源文件已存在，跳过保存: {}", targetFile.getAbsolutePath());
        }
        return fileName;
    }

    // 自定义语音 (保持同步)
    @PostMapping("/custom-voice")
    public ResponseEntity<String> customVoice(@RequestBody CustomVoiceRequest request) {
        LOGGER.info("收到自定义语音请求: {}", request);
        String url = apiBaseUrl + "/custom-voice";
        VoiceResponse response = restTemplate.postForObject(url, request, VoiceResponse.class);
        if (response != null) {
            LOGGER.info("自定义语音生成成功: {}", response.getAudioPath());
            return ResponseEntity.ok(response.getAudioPath());
        }
        LOGGER.error("调用 LLM 服务失败");
        return ResponseEntity.status(500).body("Error calling LLM server");
    }

    /**
     * 下载用户上传的源文件
     * @param fileName 文件名
     * @return 文件资源
     */
    @GetMapping("/source-file/{fileName:.+}")
    public ResponseEntity<Resource> downloadSourceFile(@PathVariable String fileName) {
        File file = new File(sourceFilePath, fileName);
        if (!file.exists()) {
            LOGGER.warn("源文件下载失败，文件不存在: {}", file.getAbsolutePath());
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                .body(resource);
    }
}
