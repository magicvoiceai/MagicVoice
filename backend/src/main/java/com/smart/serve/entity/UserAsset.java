package com.smart.serve.entity;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * 用户资产实体类
 */
@Data
@ToString
public class UserAsset {
    private Long id;
    private Long userId;
    private String assetType;
    private String assetPath;
    private String assetName;
    private Long assetSize;
    private String sha256;
    private String metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
