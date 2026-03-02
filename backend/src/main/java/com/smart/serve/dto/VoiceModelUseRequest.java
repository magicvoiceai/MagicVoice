package com.smart.serve.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class VoiceModelUseRequest {
    private Long modelId;
    private String targetText;
    private String language;
    
    // Add new fields for request params logging
    private String sourceType;
    private String refAudioPath;
}
