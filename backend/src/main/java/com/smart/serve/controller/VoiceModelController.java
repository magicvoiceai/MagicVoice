package com.smart.serve.controller;

import com.smart.serve.dto.PageResponse;
import com.smart.serve.dto.VoiceModelCreateRequest;
import com.smart.serve.dto.VoiceModelUpdateRequest;
import com.smart.serve.dto.VoiceModelUseRequest;
import com.smart.serve.entity.VoiceModel;
import com.smart.serve.entity.VoiceTask;
import com.smart.serve.service.VoiceModelService;
import com.smart.serve.service.VoiceTaskService;
import com.smart.serve.service.UserService;
import com.smart.serve.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@RestController
@RequestMapping("/api/voice/models")
public class VoiceModelController {
    private static final Logger LOGGER = LoggerFactory.getLogger(VoiceModelController.class);

    @Autowired
    private VoiceModelService voiceModelService;

    @Autowired
    private VoiceTaskService voiceTaskService;

    @Autowired
    private UserService userService;

    // 语音生成 - 使用模型
    @PostMapping("/generate")
    public ResponseEntity<String> generateVoice(@RequestBody VoiceModelUseRequest request, HttpServletRequest httpRequest) {
        Long userId = UserContext.getUserId(httpRequest);
        if (userId == null) {
            LOGGER.warn("用户未登录，无法生成语音");
            return ResponseEntity.status(401).body("User not logged in");
        }

        LOGGER.info("用户 {} 请求使用模型 {} 生成语音", userId, request.getModelId());

        // 1. 检查是否有未结束的任务
        if (voiceTaskService.hasActiveTask(userId)) {
            return ResponseEntity.status(400).body("您有正在处理的任务，请稍后再提交");
        }

        // 2. 检查信用点预算
        int requiredCredits = voiceTaskService.calculateRequiredCredits(request.getTargetText());
        com.smart.serve.entity.User user = userService.findByUserId(userId);
        if (user.getCredits() < requiredCredits) {
            return ResponseEntity.status(400).body("信用点不足，预计需要 " + requiredCredits + " 点，当前剩余 " + user.getCredits() + " 点");
        }

        try {
            VoiceTask task = voiceModelService.generateVoiceFromModel(userId, request);
            return ResponseEntity.ok(String.valueOf(task.getId()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    /**
     * 保存克隆声音模型 (修复 415 错误，使用 RequestParam 扁平化接收数据)
     */
    @PostMapping(value = "/save-clone", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> saveCloneModel(
            HttpServletRequest request,
            @RequestParam("modelName") String modelName,
            @RequestParam(value = "modelDesc", required = false) String modelDesc,
            @RequestParam("language") String language,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "isPublic", required = false) Boolean isPublic,
            @RequestParam("file") MultipartFile file){
        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            LOGGER.warn("用户未登录，无法保存克隆模型");
            return ResponseEntity.status(401).body(Map.of("error", "用户未登录"));
        }
        try {
            LOGGER.info("用户 {} 保存克隆模型: {}", userId, modelName);
            VoiceModel model = voiceModelService.saveCloneModel(userId, modelName, modelDesc, language, tags, isPublic, file);
            return ResponseEntity.ok(model);
        } catch (Exception e) {
            LOGGER.error("保存克隆模型失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 保存设计声音模型 (维持 JSON)
     */
    @PostMapping("/save-design")
    public ResponseEntity<?> saveDesignModel(
            HttpServletRequest request,
            @RequestBody VoiceModelCreateRequest modelRequest) {
        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            LOGGER.warn("用户未登录，无法保存设计模型");
            return ResponseEntity.status(401).body(Map.of("error", "用户未登录"));
        }
        try {
            LOGGER.info("用户 {} 保存设计模型: {}", userId, modelRequest.getModelName());
            VoiceModel model = voiceModelService.saveDesignModel(userId, modelRequest);
            return ResponseEntity.ok(model);
        } catch (Exception e) {
            LOGGER.error("保存设计模型失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 获取我的声音模型列表
     */
    @GetMapping("/list")
    public ResponseEntity<PageResponse<VoiceModel>> getMyModels(
            HttpServletRequest request,
            @RequestParam(value = "isPublic", required = false) Boolean isPublic,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        PageResponse<VoiceModel> response = voiceModelService.getUserModels(userId, isPublic, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取所有公开的声音模型 (公开访问)
     */
    @GetMapping("/public")
    public ResponseEntity<PageResponse<VoiceModel>> getPublicModels(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<VoiceModel> response = voiceModelService.getPublicModels(page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取模型详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getModel(HttpServletRequest request, @PathVariable Long id) {
        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "用户未登录"));
        }
        try {
            VoiceModel model = voiceModelService.getModelById(userId, id);
            return ResponseEntity.ok(model);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 更新声音模型 (支持封面图片上传)
     */
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateModel(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestParam(value = "modelName", required = false) String modelName,
            @RequestParam(value = "modelDesc", required = false) String modelDesc,
            @RequestParam(value = "isPublic", required = false) Boolean isPublic,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "coverFile", required = false) MultipartFile coverFile) {
        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            LOGGER.warn("用户未登录，无法更新模型");
            return ResponseEntity.status(401).body(Map.of("error", "用户未登录"));
        }
        try {
            LOGGER.info("用户 {} 更新模型 {}", userId, id);
            VoiceModel model = voiceModelService.updateModel(userId, id, modelName, modelDesc, isPublic, tags, coverFile);
            return ResponseEntity.ok(model);
        } catch (Exception e) {
            LOGGER.error("更新模型失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 删除声音模型
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteModel(HttpServletRequest request, @PathVariable Long id) {
        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            LOGGER.warn("用户未登录，无法删除模型");
            return ResponseEntity.status(401).body(Map.of("error", "用户未登录"));
        }
        LOGGER.info("用户 {} 尝试删除模型 {}", userId, id);
        boolean deleted = voiceModelService.deleteModel(userId, id);
        if (deleted) {
            LOGGER.info("模型 {} 删除成功", id);
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } else {
            LOGGER.warn("模型 {} 删除失败或不存在", id);
            return ResponseEntity.badRequest().body(Map.of("error", "删除失败或模型不存在"));
        }
    }

    /**
     * 获取声音模型的封面图像 (公开访问)
     */
    @GetMapping("/{id}/cover")
    public ResponseEntity<?> getModelCover(@PathVariable Long id) {
        try {
            Path filePath = voiceModelService.getModelCoverPath(id);
            if (filePath == null) {
                return ResponseEntity.notFound().build();
            }

            File file = filePath.toFile();
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = MediaType.IMAGE_JPEG_VALUE;
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 下载模型音频文件 (参考 AssetController 实现)
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<?> downloadModel(HttpServletRequest request, @PathVariable Long id) {
        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "用户未登录"));
        }
        try {
            Path filePath = voiceModelService.getModelFilePath(userId, id);
            File file = filePath.toFile();
            
            if (!file.exists()) {
                LOGGER.error("模型文件不存在: {}", filePath);
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);
            
            // 获取文件 MIME 类型
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentLength(file.length());

            // 设置下载文件名 (使用 SHA256 命名的文件名)
            headers.setContentDispositionFormData("attachment", file.getName());

            LOGGER.info("用户 {} 下载模型音频 {}, 文件: {}", userId, id, filePath);
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            LOGGER.error("读取模型文件失败", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "读取文件失败"));
        }
    }
}
