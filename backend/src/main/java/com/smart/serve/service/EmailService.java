package com.smart.serve.service;

import com.smart.serve.config.MailConfigProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Properties;

/**
 * 邮件服务类
 * 提供邮件发送功能
 */
@Service
public class EmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private MailConfigProperties mailConfigProperties;

    private JavaMailSender mailSender;

    /**
     * 获取JavaMailSender实例
     * 延迟初始化，确保配置已加载
     *
     * @return JavaMailSender实例
     */
    private JavaMailSender getMailSender() {
        if (mailSender == null) {
            JavaMailSenderImpl sender = new JavaMailSenderImpl();
            sender.setHost(mailConfigProperties.getHost());
            sender.setPort(mailConfigProperties.getPort());
            sender.setUsername(mailConfigProperties.getUsername());
            sender.setPassword(mailConfigProperties.getPassword());

            Properties props = sender.getJavaMailProperties();
            props.put("mail.transport.protocol", "smtp");

            // 配置SOCKS代理（适用于Clash的SOCKS代理端口7890）
            if (Boolean.TRUE.equals(mailConfigProperties.getProxyEnabled())) {
                props.put("mail.smtp.socks.host", mailConfigProperties.getProxyHost());
                props.put("mail.smtp.socks.port", String.valueOf(mailConfigProperties.getProxyPort()));
                LOGGER.info("邮件SOCKS代理已启用: {}:{}", mailConfigProperties.getProxyHost(), mailConfigProperties.getProxyPort());
            }

            if (Boolean.TRUE.equals(mailConfigProperties.getUseSsl())) {
                props.put("mail.smtp.ssl.enable", "true");
            }

            if (Boolean.TRUE.equals(mailConfigProperties.getUseTls())) {
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.starttls.required", "true");
            }

            props.put("mail.smtp.auth", "true");
            props.put("mail.debug", "false");

            mailSender = sender;
        }
        return mailSender;
    }

    /**
     * 发送纯文本邮件
     *
     * @param to      收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     * @return 是否发送成功
     */
    public boolean sendTextEmail(String to, String subject, String content) {
        try {
            MimeMessage message = getMailSender().createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(mailConfigProperties.getFrom());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);

            getMailSender().send(message);
            LOGGER.info("邮件发送成功 - 收件人: {}, 主题: {}", to, subject);
            return true;
        } catch (MessagingException e) {
            LOGGER.error("邮件发送失败 - 收件人: {}, 主题: {}, 错误: {}", to, subject, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 发送HTML邮件
     *
     * @param to      收件人邮箱
     * @param subject 邮件主题
     * @param content HTML格式的邮件内容
     * @return 是否发送成功
     */
    public boolean sendHtmlEmail(String to, String subject, String content) {
        try {
            MimeMessage message = getMailSender().createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(mailConfigProperties.getFrom());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);

            getMailSender().send(message);
            LOGGER.info("HTML邮件发送成功 - 收件人: {}, 主题: {}", to, subject);
            return true;
        } catch (MessagingException e) {
            LOGGER.error("HTML邮件发送失败 - 收件人: {}, 主题: {}, 错误: {}", to, subject, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 发送登录链接邮件
     *
     * @param to       收件人邮箱
     * @param loginUrl 登录链接
     * @return 是否发送成功
     */
    public boolean sendLoginLinkEmail(String to, String loginUrl) {
        String subject = "登录 Smart Serve";

        String htmlContent = "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "    <meta charset='UTF-8'>" +
                "    <style>" +
                "        body { font-family: Arial, sans-serif; line-height: 1.6; margin: 0; padding: 20px; }" +
                "        .container { max-width: 600px; margin: 0 auto; }" +
                "        .button { display: inline-block; padding: 12px 24px; background-color: #4CAF50; color: white; " +
                "                   text-decoration: none; border-radius: 4px; margin-top: 20px; }" +
                "        .warning { color: #ff6b6b; margin-top: 20px; font-size: 14px; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <h2>欢迎登录 Smart Serve</h2>" +
                "        <p>您好，</p>" +
                "        <p>您请求登录 Smart Serve。请点击下方的按钮完成登录：</p>" +
                "        <p><a href='" + loginUrl + "' class='button'>点击登录</a></p>" +
                "        <p>如果按钮无法点击，请复制以下链接到浏览器地址栏：</p>" +
                "        <p style='word-break: break-all; color: #666;'>" + loginUrl + "</p>" +
                "        <p class='warning'>⚠️ 此链接将在5分钟后失效，请尽快使用。</p>" +
                "        <p>如果您没有请求登录此账户，请忽略此邮件。</p>" +
                "        <hr style='margin: 30px 0; border: none; border-top: 1px solid #eee;'>" +
                "        <p style='color: #999; font-size: 12px;'>此邮件由系统自动发送，请勿回复。</p>" +
                "    </div>" +
                "</body>" +
                "</html>";

        return sendHtmlEmail(to, subject, htmlContent);
    }

    /**
     * 发送系统通知邮件
     *
     * @param subject 邮件主题
     * @param content 邮件内容
     * @return 是否发送成功
     */
    public boolean sendSystemNotification(String subject, String content) {
        String systemEmail = mailConfigProperties.getSystemNotificationEmail();
        if (systemEmail == null || systemEmail.trim().isEmpty()) {
            LOGGER.warn("系统通知邮箱未配置，跳过发送通知: {}", subject);
            return false;
        }

        String htmlContent = "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "    <meta charset='UTF-8'>" +
                "    <style>" +
                "        body { font-family: Arial, sans-serif; line-height: 1.6; margin: 0; padding: 20px; }" +
                "        .container { max-width: 600px; margin: 0 auto; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <h2>系统通知</h2>" +
                "        <p>" + content + "</p>" +
                "        <hr style='margin: 30px 0; border: none; border-top: 1px solid #eee;'>" +
                "        <p style='color: #999; font-size: 12px;'>此邮件由系统自动发送，请勿回复。</p>" +
                "    </div>" +
                "</body>" +
                "</html>";

        return sendHtmlEmail(systemEmail, subject, htmlContent);
    }
}
