package com.smart.serve.controller;

import com.smart.serve.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * 用于测试邮件发送功能
 * 生产环境使用时请删除或禁用
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private EmailService emailService;

    /**
     * 测试发送登录链接邮件
     * POST /api/test/send-login-link
     * 请求体: { "to": "your-email@example.com" }
     *
     * @param request 包含to字段的请求
     * @return 发送结果
     */
    @PostMapping("/send-login-link")
    public Map<String, Object> testSendLoginLink(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        String to = request.get("to");

        if (to == null || to.isEmpty()) {
            response.put("success", false);
            response.put("message", "请提供收件人邮箱地址");
            return response;
        }

        // 生成测试登录链接
        String testLoginUrl = "http://localhost:3000/auth/email/verify?token=test-token-" + System.currentTimeMillis();

        boolean success = emailService.sendLoginLinkEmail(to, testLoginUrl);

        response.put("success", success);
        if (success) {
            response.put("message", "测试邮件发送成功，请检查邮箱: " + to);
            response.put("testUrl", testLoginUrl);
        } else {
            response.put("message", "邮件发送失败，请检查邮件配置");
        }

        return response;
    }

    /**
     * 测试发送纯文本邮件
     * POST /api/test/send-text
     * 请求体: { "to": "your-email@example.com" }
     */
    @PostMapping("/send-text")
    public Map<String, Object> testSendTextEmail(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        String to = request.get("to");

        if (to == null || to.isEmpty()) {
            response.put("success", false);
            response.put("message", "请提供收件人邮箱地址");
            return response;
        }

        String subject = "Smart Serve 测试邮件";
        String content = "这是一封测试邮件，用于验证邮件发送功能是否正常。\n\n发送时间: " + new java.util.Date();

        boolean success = emailService.sendTextEmail(to, subject, content);

        response.put("success", success);
        response.put("message", success ? "纯文本邮件发送成功" : "邮件发送失败");
        return response;
    }

    /**
     * 测试发送HTML邮件
     * POST /api/test/send-html
     * 请求体: { "to": "your-email@example.com" }
     */
    @PostMapping("/send-html")
    public Map<String, Object> testSendHtmlEmail(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        String to = request.get("to");

        if (to == null || to.isEmpty()) {
            response.put("success", false);
            response.put("message", "请提供收件人邮箱地址");
            return response;
        }

        String subject = "Smart Serve HTML测试邮件";
        String content = "<html><body>" +
                "<h1 style='color: #4CAF50;'>HTML邮件测试</h1>" +
                "<p>这是一封HTML格式的测试邮件。</p>" +
                "<p style='color: blue; font-weight: bold;'>蓝色加粗文字测试</p>" +
                "<hr>" +
                "<p style='color: #999;'>发送时间: " + new java.util.Date() + "</p>" +
                "</body></html>";

        boolean success = emailService.sendHtmlEmail(to, subject, content);

        response.put("success", success);
        response.put("message", success ? "HTML邮件发送成功" : "邮件发送失败");
        return response;
    }
}
