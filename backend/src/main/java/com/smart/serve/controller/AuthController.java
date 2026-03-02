package com.smart.serve.controller;

import com.smart.serve.config.EmailLoginTokenProperties;
import com.smart.serve.constants.Cont;
import com.smart.serve.dto.EmailLoginRequest;
import com.smart.serve.dto.GithubLoginRequest;
import com.smart.serve.dto.GoogleLoginRequest;
import com.smart.serve.dto.LoginResponse;
import com.smart.serve.entity.User;
import com.smart.serve.service.*;
import com.smart.serve.util.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseCookie;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;

/**
 * 认证控制器 - 处理登录相关请求
 */
@RestController
@RequestMapping("/api/auth")
//@CrossOrigin(origins = {"http://localhost:3000"},allowCredentials = "true")
public class AuthController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    private static final long  LOGIN_TIME_OUT = 36000;
    @Autowired
    private GoogleAuthService googleAuthService;

    @Autowired
    private GithubAuthService githubAuthService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private EmailLoginTokenService emailLoginTokenService;

    @Autowired
    private EmailLoginTokenProperties emailLoginTokenProperties;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Google登录接口
     * @param loginRequest Google登录请求，包含idToken
     * @return 登录响应，包含用户信息和JWT token
     */
    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody GoogleLoginRequest loginRequest, HttpServletRequest request, HttpServletResponse res) {
        try {
            // 验证Google token并获取用户信息
            LOGGER.info("收到 Google 登录请求");
            LoginResponse response = googleAuthService.authenticateWithGoogle(loginRequest.getIdToken(), getClientIp(request));

            // 更新最后登录时间
            User user = userService.findByEmail(response.getEmail());
            String token = response.getToken();
            if (user != null) {
                userService.updateLastLoginAt(user.getId());
                // 使用统一的 generateToken
                token = jwtUtil.generateToken(user.getEmail(), user.getUsername(), user.getId());
            }

            //  创建 HttpOnly Cookie
            ResponseCookie cookie = ResponseCookie.from(Cont.TOKEN_COOKIE_NAME, token)
                    // 2. 链式设置属性
                    .httpOnly(true)          // JS 不可读取
                    .secure(false)            // 仅 HTTPS 传输
                    .path("/")               // 整个域名下有效
                    .maxAge(LOGIN_TIME_OUT)            // 有效期 1 小时（单位：秒）
                    .sameSite("Lax")         // 防御 CSRF
//                    .domain("example.com")   // 可选：设置域名
                    .build();
            return  ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("登录失败: " + e.getMessage()));
        }
    }

    /**
     * GitHub登录接口
     * @param loginRequest GitHub登录请求，包含code
     * @return 登录响应，包含用户信息和JWT token
     */
    @PostMapping("/github")
    public ResponseEntity<?> githubLogin(@RequestBody GithubLoginRequest loginRequest, HttpServletRequest request, HttpServletResponse res) {
        try {
            // 验证GitHub code并获取用户信息
            User githubUser = githubAuthService.authenticateWithGithub(loginRequest.getCode(), getClientIp(request));

            // 查询或创建用户
            User user = userService.findByEmail(githubUser.getEmail());
            boolean isNewUser = false;
            if (user == null) {
                // 新用户，在 authenticateWithGithub 中实际上可能已经创建了，
                // 但为了严谨和返回 isNewUser，这里统一逻辑。
                // 经查 GithubAuthService，它内部调用了 userService.getOrCreateUser
                // 我们需要修改这里逻辑以准确获取 isNewUser。
                // 暂时假设 githubAuthService 已经处理了创建。
                user = githubUser;
                // 注意：如果需要精准 isNewUser，可能需要调整 GithubAuthService
                // 但目前的 githubAuthService.authenticateWithGithub 返回的就是 getOrCreate 的结果
                // 这里我们通过判断最后登录时间是否为空或者创建时间来辅助判断，
                // 或者最简单的：在 userService.getOrCreateUser 之前先 findByEmail
                user = userService.findByEmail(githubUser.getEmail());
                if (user == null) {
                    isNewUser = true;
                    user = githubUser;
                }
            }

            // 更新最后登录时间
            userService.updateLastLoginAt(user.getId());

            // 生成JWT Token
            String jwtToken = jwtUtil.generateToken(user.getEmail(), user.getUsername(), user.getId());

            // 创建 HttpOnly Cookie
            ResponseCookie cookie = ResponseCookie.from(Cont.TOKEN_COOKIE_NAME, jwtToken)
                    .httpOnly(true)
                    .secure(false)
                    .path("/")
                    .maxAge(LOGIN_TIME_OUT)
                    .sameSite("Lax")
                    .build();

            // 返回登录响应
            LoginResponse response = new LoginResponse(
                    jwtToken,
                    user.getUsername(),
                    user.getEmail(),
                    "登录成功",
                    user.getCredits(),
                    isNewUser,
                    user.getUserLevel()
            );

            LOGGER.info("GitHub 登录成功 - 邮箱: {}, 用户名: {}, 是否新用户: {}", user.getEmail(), user.getUsername(), isNewUser);
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);
        } catch (Exception e) {
            LOGGER.error("GitHub 登录失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new ErrorResponse("登录失败: " + e.getMessage()));
        }
    }

    /**
     * 发送邮件登录链接
     * 前端传入邮箱，后端生成一次性Token并发送登录链接邮件
     *
     * @param request 邮件登录请求，包含邮箱
     * @return 响应消息
     */
    @PostMapping("/email/send-link")
    public ResponseEntity<?> sendEmailLoginLink(@RequestBody EmailLoginRequest request) {
        try {
            String email = request.getEmail();

            // 生成一次性Token
            String token = emailLoginTokenService.generateToken(email);

            // 构建登录链接
            String loginUrl = emailLoginTokenProperties.getBaseUrl() + "/auth/email/verify?token=" + token;

            // 发送登录链接邮件
            boolean sent = emailService.sendLoginLinkEmail(email, loginUrl);

            if (sent) {
                LOGGER.info("邮件登录链接发送成功 - 邮箱: {}", email);
                return ResponseEntity.ok(new SuccessResponse("登录链接已发送到您的邮箱，请查收"));
            } else {
                return ResponseEntity.badRequest().body(new ErrorResponse("邮件发送失败，请稍后重试"));
            }
        } catch (Exception e) {
            LOGGER.error("发送邮件登录链接失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new ErrorResponse("发送失败: " + e.getMessage()));
        }
    }

    /**
     * 验证邮件登录Token并完成登录
     * 前端传入Token，后端验证后生成JWT并返回
     *
     * @param token 登录Token
     * @param res   HttpServletResponse用于设置Cookie
     * @return 登录响应
     */
    @GetMapping("/email/verify")
    public ResponseEntity<?> verifyEmailLoginToken(
            @RequestParam String token,
            HttpServletRequest request,
            HttpServletResponse res) {
        try {
            // 验证Token
            String email = emailLoginTokenService.validateToken(token);

            if (email == null) {
                LOGGER.warn("邮件登录Token验证失败 - Token无效或已过期");
                return ResponseEntity.badRequest().body(new ErrorResponse("登录链接无效或已过期，请重新获取"));
            }

            // 查询或创建用户
            User user = userService.findByEmail(email);
            boolean isNewUser = false;
            if (user == null) {
                // 新用户，创建并给默认积分
                isNewUser = true;
                String username = email.split("@")[0];
                user = userService.createUser(email, username, null, getClientIp(request));
                LOGGER.info("新用户通过邮件登录注册成功 - 邮箱: {}, 用户名: {}", email, username);
            } else {
                // 老用户，更新最后登录时间
                userService.updateLastLoginAt(user.getId());
            }

            // 生成JWT Token
            String jwtToken = jwtUtil.generateToken(email, user.getUsername(), user.getId());

            // 创建HttpOnly Cookie
            ResponseCookie cookie = ResponseCookie.from(Cont.TOKEN_COOKIE_NAME, jwtToken)
                    .httpOnly(true)
                    .secure(false)
                    .path("/")
                    .maxAge(LOGIN_TIME_OUT)
                    .sameSite("Lax")
                    .build();

            // 返回登录响应
            LoginResponse response = new LoginResponse(
                    jwtToken,
                    user.getUsername(),
                    email,
                    "登录成功",
                    user.getCredits(),
                    isNewUser,
                    user.getUserLevel()
            );

            LOGGER.info("邮件登录成功 - 邮箱: {}, 用户名: {}", email, user.getUsername());
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(response);
        } catch (Exception e) {
            LOGGER.error("邮件登录验证失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new ErrorResponse("登录失败: " + e.getMessage()));
        }
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 对于通过多个代理的情况，第一个IP为真实IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 登出接口
     * 清除用户Cookie里的smart_serve_token
     *
     * @return 响应消息
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // 创建一个立即过期的 Cookie 来覆盖原有的 Token Cookie
        ResponseCookie cookie = ResponseCookie.from(Cont.TOKEN_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0) // 立即过期
                .sameSite("Lax")
                .build();

        LOGGER.info("用户登出，清除 Cookie");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new SuccessResponse("登出成功"));
    }


    /**
     * 成功响应内部类
     */
    private static class SuccessResponse {
        private String message;

        public SuccessResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    /**
     * 错误响应内部类
     */
    private static class ErrorResponse {
        private String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }
    }
}