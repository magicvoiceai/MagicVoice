package com.smart.serve.dto;

import lombok.Data;

/**
 * 更新声音模型请求
 */
@Data
public class VoiceModelUpdateRequest {
    private String modelName;
    private String modelDesc;
    private Boolean isPublic;
    private String tags;
    private String coverFilePath;
}
