package com.smart.serve.dto;

import lombok.Data;

@Data
public class CustomVoiceRequest {
    private String text;
    private String language;
    private String speaker;
    private String instruct;
    private String model = "1.7B";


}
