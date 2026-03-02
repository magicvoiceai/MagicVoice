package com.smart.serve.dto;

/**
 * GitHub 登录请求 DTO
 */
public class GithubLoginRequest {
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
