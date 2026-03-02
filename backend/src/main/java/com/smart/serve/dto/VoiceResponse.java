package com.smart.serve.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class VoiceResponse {
    private boolean success;
    private String audioPath;
    private String message;

    private String audioSha256;

}
