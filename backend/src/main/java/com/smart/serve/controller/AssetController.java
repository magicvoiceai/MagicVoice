package com.smart.serve.controller;

import com.smart.serve.entity.UserAsset;
import com.smart.serve.service.UserAssetService;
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

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * 资产下载控制器
 */
@RestController
@RequestMapping("/api/asset")
public class AssetController {
    private static final Logger LOGGER = LoggerFactory.getLogger(AssetController.class);

    @Autowired
    private UserAssetService userAssetService;

    /**
     * 根据资产 ID 下载资产
     * @param assetId 资产 ID
     * @param httpRequest HTTP 请求
     * @return 资产文件或错误信息
     */
    @GetMapping("/download/id/{assetId}")
    public ResponseEntity<?> downloadById(@PathVariable("assetId") Long assetId, HttpServletRequest httpRequest) {
        Long userId = UserContext.getUserId(httpRequest);
        if (userId == null) {
            LOGGER.warn("资产下载失败：用户未登录");
            return ResponseEntity.status(401).body("{\"error\":\"用户未登录\"}");
        }

        UserAsset asset = userAssetService.findById(assetId);
        return serveFile(asset, userId);
    }

    /**
     * 根据 SHA256 下载资产
     * @param sha256 资产的 SHA256 哈希值
     * @param httpRequest HTTP 请求
     * @return 资产文件或错误信息
     */
    @GetMapping("/download/{sha256}")
    public ResponseEntity<?> downloadBySha256(@PathVariable("sha256") String sha256, HttpServletRequest httpRequest) {
        // 验证 SHA256 格式（应为64位十六进制字符串）
        if (!isValidSha256(sha256)) {
            LOGGER.warn("无效的 SHA256 格式: {}", sha256);
            return ResponseEntity.badRequest().body("{\"error\":\"SHA256 格式无效\"}");
        }

        // 获取当前用户 ID
        Long userId = UserContext.getUserId(httpRequest);
        if (userId == null) {
            LOGGER.warn("资产下载失败：用户未登录");
            return ResponseEntity.status(401).body("{\"error\":\"用户未登录\"}");
        }

        // 查询资产
        UserAsset asset = userAssetService.findBySha256(sha256);
        return serveFile(asset, userId);
    }

    /**
     * 统一处理资产文件返回逻辑
     * @param asset 资产实体
     * @param userId 当前用户ID
     * @return ResponseEntity
     */
    private ResponseEntity<?> serveFile(UserAsset asset, Long userId) {
        if (asset == null) {
            LOGGER.warn("资产下载失败：资产不存在");
            return ResponseEntity.notFound().build();
        }

        // 验证资产归属
        if (!asset.getUserId().equals(userId)) {
            LOGGER.warn("用户 {} 无权访问资产 {}, 资产属于用户 {}", userId, asset.getId(), asset.getUserId());
            return ResponseEntity.status(403).body("{\"error\":\"无权访问该资产\"}");
        }

        // 检查文件是否存在
        File file = new File(asset.getAssetPath());
        if (!file.exists()) {
            LOGGER.error("资产文件不存在: {}", asset.getAssetPath());
            return ResponseEntity.notFound().build();
        }

        // 创建资源
        Resource resource = new FileSystemResource(file);

        try {
            // 获取文件 MIME 类型
            String contentType = Files.probeContentType(file.toPath());
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentLength(file.length());

            // 设置下载文件名
            String fileName = asset.getAssetName()+"."+file.getName().split("\\.")[1];

            headers.setContentDispositionFormData("attachment", fileName);

            LOGGER.info("用户 {} 下载资产 {}, 文件: {}", userId, asset.getId(), asset.getAssetPath());
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);
        } catch (IOException e) {
            LOGGER.error("读取文件失败: {}", asset.getAssetPath(), e);
            return ResponseEntity.internalServerError().body("{\"error\":\"读取文件失败\"}");
        }
    }

    /**
     * 验证 SHA256 格式（64位十六进制字符串）
     * @param sha256 待验证的字符串
     * @return true 如果格式正确
     */
    private boolean isValidSha256(String sha256) {
        if (sha256 == null || sha256.length() != 64) {
            return false;
        }
        for (char c : sha256.toCharArray()) {
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) {
                return false;
            }
        }
        return true;
    }
}
