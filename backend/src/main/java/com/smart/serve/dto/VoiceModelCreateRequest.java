package com.smart.serve.dto;

import lombok.Data;

/**
 * 保存声音模型请求
 */
@Data
public class VoiceModelCreateRequest {
    private String modelName;
    private String modelDesc;
    private String language;
    private String designRef; // 针对设计模型
    private Boolean isPublic;
    private String tags;
    private String coverFilePath;
}
