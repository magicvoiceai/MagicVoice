package com.smart.serve.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class SeedVCResponse {
    @JsonProperty("success")
    private boolean success;

    @JsonProperty("stream_audio_path")
    private String streamAudioPath;

    @JsonProperty("full_audio_path")
    private String fullAudioPath;

    @JsonProperty("message")
    private String message;
}
