package com.smart.serve.service;

import com.smart.serve.entity.UserAsset;
import com.smart.serve.mapper.UserAssetMapper;
import com.smart.serve.util.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;

/**
 * 用户资产服务类
 */
@Service
public class UserAssetService {

    private static final Logger logger = Logger.getLogger(UserAssetService.class);

    @Autowired
    private UserAssetMapper userAssetMapper;

    @Value("${asset.base-path}")
    private String assetBasePath;

    /**
     * 计算文件的 SHA256 哈希值
     * @param filePath 文件路径
     * @return SHA256 哈希值，失败返回 null
     */
    public String calculateSha256(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                logger.warn("文件不存在: {}", filePath);
                return null;
            }

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            byte[] hashBytes = digest.digest(fileBytes);

            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            logger.error("SHA-256 算法不可用", e);
            return null;
        } catch (IOException e) {
            logger.error("读取文件失败: {}", filePath, e);
            return null;
        }
    }

    /**
     * 移动文件到用户目录并以 SHA256 命名
     * @param userId 用户 ID
     * @param originalFilePath 原始文件路径
     * @param sha256 文件 SHA256 哈希值
     * @return 新文件路径，失败返回 null
     */
    private String moveFileToUserDir(Long userId, String originalFilePath, String sha256) {
        try {
            File originalFile = new File(originalFilePath);
            if (!originalFile.exists()) {
                logger.warn("原始文件不存在: {}", originalFilePath);
                return null;
            }

            // 获取文件后缀
            String originalFileName = originalFile.getName();
            String fileExtension = "";
            int lastDotIndex = originalFileName.lastIndexOf('.');
            if (lastDotIndex > 0) {
                fileExtension = originalFileName.substring(lastDotIndex);
            }

            // 创建用户目录
            Path userDirPath = Paths.get(assetBasePath, String.valueOf(userId));
            Files.createDirectories(userDirPath);
            logger.info("用户目录: {}", userDirPath);

            // 新文件路径：用户目录/SHA256.后缀
            Path newFilePath = userDirPath.resolve(sha256 + fileExtension);

            // 移动文件
            Files.move(originalFile.toPath(), newFilePath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("文件已移动: {} -> {}", originalFilePath, newFilePath);

            return newFilePath.toString();
        } catch (IOException e) {
            logger.error("文件移动失败: {}", originalFilePath, e);
            return null;
        }
    }

    /**
     * 创建或获取用户资产
     * @param userId 用户 ID
     * @param assetType 资产类型
     * @param assetPath 资产路径
     * @param assetName 资产名称
     * @return 创建或获取的资产实体
     */
    public UserAsset createOrGetAsset(Long userId, String assetType, String assetPath, String assetName) {
        String sha256 = calculateSha256(assetPath);
        if (sha256 == null) {
            logger.error("无法计算文件 SHA256: {}", assetPath);
            return null;
        }

        // 检查是否已存在相同 SHA256 的资产
        UserAsset existingAsset = userAssetMapper.findBySha256AndUserId(sha256, userId);
        if (existingAsset != null) {
            logger.info("资产已存在，ID: {}, SHA256: {}", existingAsset.getId(), sha256);
            return existingAsset;
        }

        // 移动文件到用户目录并以 SHA256 命名
        String newAssetPath = moveFileToUserDir(userId, assetPath, sha256);
        if (newAssetPath == null) {
            logger.error("文件移动失败: {}", assetPath);
            return null;
        }

        // 创建新资产
        File file = new File(newAssetPath);
        Long fileSize = file.exists() ? file.length() : null;

        UserAsset asset = new UserAsset();
        asset.setUserId(userId);
        asset.setAssetType(assetType);
        asset.setAssetPath(newAssetPath);
        asset.setAssetName(assetName);
        asset.setAssetSize(fileSize);
        asset.setSha256(sha256);
        asset.setCreatedAt(LocalDateTime.now());
        asset.setUpdatedAt(LocalDateTime.now());

        int result = userAssetMapper.insert(asset);
        if (result > 0) {
            logger.info("资产创建成功，ID: {}, SHA256: {}", asset.getId(), sha256);
            return asset;
        } else {
            logger.error("资产创建失败");
            return null;
        }
    }

    /**
     * 创建语音资产
     * @param userId 用户 ID
     * @param assetPath 音频路径
     * @param assetName 音频名称
     * @return 创建的资产实体
     */
    public UserAsset createVoiceAsset(Long userId, String assetPath, String assetName) {
        return createOrGetAsset(userId, "audio", assetPath, assetName);
    }

    /**
     * 根据 ID 查询资产
     * @param id 资产 ID
     * @return 资产实体
     */
    public UserAsset findById(Long id) {
        return userAssetMapper.findById(id);
    }

    /**
     * 根据 SHA256 查询资产
     * @param sha256 SHA256 哈希值
     * @return 资产实体
     */
    public UserAsset findBySha256(String sha256) {
        return userAssetMapper.findBySha256(sha256);
    }

    /**
     * 删除资产
     * @param id 资产 ID
     * @return 是否删除成功
     */
    public boolean deleteById(Long id) {
        return userAssetMapper.deleteById(id) > 0;
    }
}
