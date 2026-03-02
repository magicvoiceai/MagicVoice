package com.smart.serve.entity;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * 用户声音模型实体类
 */
@Data
@ToString
public class VoiceModel {
    private Long id;
    private Long userId;
    private String modelName;
    private String modelDesc;
    private String sourceType;
    private String language;
    private String cloneRef;
    private String designRef;
    private Boolean isPublic;
    private String tags;
    private Integer useCount;
    private String authorName;
    private String authorAvatar;
    private String coverFilePath;
    private String promptFilePath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
