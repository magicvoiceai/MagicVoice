package com.smart.serve.dto;

import jdk.jfr.DataAmount;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class VoiceDesignRequest {
    private String text;
    private String language;
    private String voice_description;


}
