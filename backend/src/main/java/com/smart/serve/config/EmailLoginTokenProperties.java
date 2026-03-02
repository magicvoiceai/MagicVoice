package com.smart.serve.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 邮件登录Token配置属性类
 * 从配置文件中读取邮件登录Token相关配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "email.login.token")
public class EmailLoginTokenProperties {

    /**
     * Token有效期（秒）
     * 默认300秒（5分钟）
     */
    private Integer expirySeconds = 300;

    /**
     * 加密密钥（用于Token加密/解密）
     * 至少256位（32字节）
     */
    private String secretKey;

    /**
     * 登录链接的基础URL
     * 前端页面会附加token参数
     */
    private String baseUrl;
}
