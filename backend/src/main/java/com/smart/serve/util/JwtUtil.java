package com.smart.serve.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * JWT 工具类 - 用于生成、解析和验证 JWT Token
 */
@Component
public class JwtUtil {

    public static final String JWT_SECRET = "************************************************************";
    public static final long JWT_EXPIRATION = 10 * 60 * 60 * 1000; // 10小时
    private static final long REFRESH_WINDOW = 60 * 60 * 1000; // 20分钟刷新窗口

    private final SecretKey key;

    public JwtUtil() {
        this.key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 JWT Token
     * @param email 用户邮箱
     * @param name 用户名
     * @param userId 用户 ID
     * @return JWT Token 字符串
     */
    public String generateToken(String email, String name, Long userId) {
        return io.jsonwebtoken.Jwts.builder()
                .subject(email)
                .claim("name", name)
                .claim("userId", userId)
                .issuedAt(new java.util.Date())
                .expiration(new java.util.Date(System.currentTimeMillis() + JWT_EXPIRATION))
                .id(java.util.UUID.randomUUID().toString())
                .signWith(key)
                .compact();
    }

    /**
     * 检查是否需要刷新 Token (离过期时间不足 20 分钟)
     * @param token JWT Token 字符串
     * @return true 如果需要刷新，false 否则
     */
    public boolean shouldRefresh(String token) {
        try {
            Claims claims = parseToken(token);
            java.util.Date expiration = claims.getExpiration();
            if (expiration == null) {
                return false;
            }
            long timeUntilExpiration = expiration.getTime() - System.currentTimeMillis();
            // 如果已经在过期时间前 20 分钟内，且还没过期
            return timeUntilExpiration > 0 && timeUntilExpiration < REFRESH_WINDOW;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 解析 JWT Token
     * @param token JWT Token 字符串
     * @return Claims 包含 token 中的声明信息
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 验证 Token 是否有效
     * @param token JWT Token 字符串
     * @return true 如果有效，false 如果无效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从 Token 中获取用户邮箱
     * @param token JWT Token 字符串
     * @return 用户邮箱
     */
    public String getEmailFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    /**
     * 从 Token 中获取用户名
     * @param token JWT Token 字符串
     * @return 用户名
     */
    public String getNameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("name", String.class);
    }

    /**
     * 从 Token 中获取用户 ID
     * @param token JWT Token 字符串
     * @return 用户 ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        Number userId = claims.get("userId", Number.class);
        return userId != null ? userId.longValue() : null;
    }
}
