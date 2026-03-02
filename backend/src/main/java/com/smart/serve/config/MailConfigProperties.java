package com.smart.serve.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 邮件配置属性类
 * 从配置文件中读取邮件相关配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "mail")
public class MailConfigProperties {

    /**
     * SMTP服务器主机
     */
    private String host;

    /**
     * SMTP服务器端口
     */
    private Integer port;

    /**
     * 发件人邮箱地址
     */
    private String username;

    /**
     * 发件人邮箱密码或应用专用密码
     */
    private String password;

    /**
     * 发件人显示名称和邮箱
     * 格式：Display Name <email@example.com>
     */
    private String from;

    /**
     * 是否使用SSL
     */
    private Boolean useSsl = false;

    /**
     * 是否使用TLS
     */
    private Boolean useTls = true;

    /**
     * 代理主机
     */
    private String proxyHost;

    /**
     * 代理端口
     */
    private Integer proxyPort;

    /**
     * 是否启用代理
     */
    private Boolean proxyEnabled = false;

    /**
     * 系统通知邮箱地址
     */
    private String systemNotificationEmail;
}
