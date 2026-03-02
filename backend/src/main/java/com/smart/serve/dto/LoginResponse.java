package com.smart.serve.dto;

/**
 * 登录响应DTO
 */
public class LoginResponse {
    private String token;
    private String username;
    private String email;
    private String message;
    private Integer credits;
    private Integer userLevel;
    private Boolean isNewUser;

    public LoginResponse() {
    }

    public LoginResponse(String token, String username, String email, String message) {
        this.token = token;
        this.username = username;
        this.email = email;
        this.message = message;
    }

    public LoginResponse(String token, String username, String email, String message, Integer credits) {
        this.token = token;
        this.username = username;
        this.email = email;
        this.message = message;
        this.credits = credits;
    }

    public LoginResponse(String token, String username, String email, String message, Integer credits, Boolean isNewUser) {
        this(token, username, email, message, credits, isNewUser, 0);
    }

    public LoginResponse(String token, String username, String email, String message, Integer credits, Boolean isNewUser, Integer userLevel) {
        this.token = token;
        this.username = username;
        this.email = email;
        this.message = message;
        this.credits = credits;
        this.isNewUser = isNewUser;
        this.userLevel = userLevel;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public Integer getUserLevel() {
        return userLevel;
    }

    public void setUserLevel(Integer userLevel) {
        this.userLevel = userLevel;
    }

    public Boolean getIsNewUser() {
        return isNewUser;
    }

    public void setIsNewUser(Boolean isNewUser) {
        this.isNewUser = isNewUser;
    }
}
