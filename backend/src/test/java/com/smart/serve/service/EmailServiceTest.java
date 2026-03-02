package com.smart.serve.service;

import com.smart.serve.app.SmartServeApplication;
import com.smart.serve.config.MailConfigProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * EmailService测试类
 * 测试邮件发送功能
 */
@SpringBootTest(classes = SmartServeApplication.class)
@ActiveProfiles("dev")
public class EmailServiceTest {

    @Autowired
    private EmailService emailService;

    @Autowired
    private MailConfigProperties mailConfigProperties;

    @Test
    public void testMailConfigProperties() {
        assertNotNull(mailConfigProperties, "MailConfigProperties should not be null");
        assertNotNull(mailConfigProperties.getHost(), "Host should not be null");
        assertEquals(587, mailConfigProperties.getPort());
        assertNotNull(mailConfigProperties.getUsername(), "Username should not be null");
        assertNotNull(mailConfigProperties.getFrom(), "From should not be null");
        System.out.println(mailConfigProperties.getProxyEnabled());
    }

    @Test
    public void testServiceNotNull() {
        assertNotNull(emailService, "EmailService should not be null");
    }

    /**
     * 测试发送登录链接邮件
     * 运行此测试会发送邮件到 34917620@qq.com
     */
    @Test
    public void testSendEmail() {
        String toEmail = "your_test_email@qq.com"; // 测试邮箱
        String testLoginUrl = "http://localhost:3000/auth/email/verify?token=test-token-12345";

        boolean result = emailService.sendLoginLinkEmail(toEmail, testLoginUrl);

        assertTrue(result, "邮件发送应该成功");
    }

    /**
     * 测试发送纯文本邮件
     */
    @Test
    public void testSendTextEmail() {
        String toEmail = "your_test_email@qq.com"; // 测试邮箱
        String subject = "测试邮件";
        String content = "这是一封测试邮件，用于验证邮件发送功能是否正常。\n\n发送时间: " + new java.util.Date();

        boolean result = emailService.sendTextEmail(toEmail, subject, content);

        assertTrue(result, "纯文本邮件发送应该成功");
    }

    /**
     * 测试发送HTML邮件
     */
    @Test
    public void testSendHtmlEmail() {
        String toEmail = "your_test_email@qq.com"; // 测试邮箱
        String subject = "HTML测试邮件";
        String content = "<html><body>" +
                "<h1>HTML邮件测试</h1>" +
                "<p>这是一封HTML格式的测试邮件。</p>" +
                "<p style='color: blue;'>蓝色文字测试</p>" +
                "</body></html>";

        boolean result = emailService.sendHtmlEmail(toEmail, subject, content);

        assertTrue(result, "HTML邮件发送应该成功");
    }
}
