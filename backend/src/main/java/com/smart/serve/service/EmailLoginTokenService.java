package com.smart.serve.service;

import com.smart.serve.config.EmailLoginTokenProperties;
import com.smart.serve.entity.User;
import com.smart.serve.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

/**
 * 邮件登录Token服务类
 * 提供一次性登录Token的生成和验证功能
 *
 * Token格式: Base64(加密(随机字符串 + 时间戳))
 * 加密方式: AES-GCM-256
 */
@Service
public class EmailLoginTokenService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailLoginTokenService.class);

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int GCM_IV_LENGTH = 12;
    private static final int RANDOM_STRING_LENGTH = 32;

    @Autowired
    private EmailLoginTokenProperties tokenProperties;

    @Autowired
    private UserService userService;

    /**
     * 生成一次性登录Token
     *
     * @param email 用户邮箱
     * @return Token字符串
     */
    public String generateToken(String email) {
        try {
            // 生成随机字符串（用于Token验证）
            String randomString = generateRandomString();

            // 获取当前时间戳
            long timestamp = Instant.now().getEpochSecond();

            // 构建加密数据: 随机字符串 + 邮箱 + 时间戳
            // 使用分隔符确保解密时能正确解析
            String dataToEncode = randomString + "|" + email + "|" + timestamp;

            // 加密并转换为Base64
            String token = encrypt(dataToEncode);

            LOGGER.info("生成登录Token成功 - 邮箱: {}", email);
            return token;
        } catch (Exception e) {
            LOGGER.error("生成登录Token失败 - 邮箱: {}, 错误: {}", email, e.getMessage(), e);
            throw new RuntimeException("生成登录Token失败", e);
        }
    }

    /**
     * 验证一次性登录Token
     *
     * @param token Token字符串
     * @return 验证成功返回用户邮箱，失败返回null
     */
    public String validateToken(String token) {
        try {
            // 解密Token
            String decryptedData = decrypt(token);

            // 解析数据: 随机字符串|邮箱|时间戳
            String[] parts = decryptedData.split("\\|");
            if (parts.length != 3) {
                LOGGER.warn("Token格式无效");
                return null;
            }

            String randomString = parts[0];
            String email = parts[1];
            long tokenTimestamp;

            try {
                tokenTimestamp = Long.parseLong(parts[2]);
            } catch (NumberFormatException e) {
                LOGGER.warn("Token时间戳格式无效");
                return null;
            }

            // 获取当前时间戳
            long currentTimestamp = Instant.now().getEpochSecond();

            // 检查时间差是否在允许范围内
            long timeDiff = currentTimestamp - tokenTimestamp;
            long expirySeconds = tokenProperties.getExpirySeconds();

            if (timeDiff > expirySeconds) {
                LOGGER.warn("Token已过期 - 邮箱: {}, 时间差: {}秒", email, timeDiff);
                return null;
            }

            if (timeDiff < 0) {
                LOGGER.warn("Token时间戳无效 - 邮箱: {}, 时间戳: {}", email, tokenTimestamp);
                return null;
            }

            LOGGER.info("Token验证成功 - 邮箱: {}, 时间差: {}秒", email, timeDiff);
            return email;
        } catch (Exception e) {
            LOGGER.error("Token验证失败 - 错误: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 生成随机字符串
     *
     * @return 随机字符串
     */
    private String generateRandomString() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[RANDOM_STRING_LENGTH];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * 加密字符串
     *
     * @param plaintext 明文
     * @return Base64编码的密文
     * @throws Exception 加密失败时抛出
     */
    private String encrypt(String plaintext) throws Exception {
        // 获取密钥
        SecretKey key = getSecretKey();

        // 生成随机IV
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        // 初始化加密器
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        // 加密数据
        byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        // 组合IV和密文
        ByteBuffer buffer = ByteBuffer.allocate(iv.length + ciphertext.length);
        buffer.put(iv);
        buffer.put(ciphertext);

        // 返回Base64编码
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer.array());
    }

    /**
     * 解密字符串
     *
     * @param ciphertext Base64编码的密文
     * @return 明文
     * @throws Exception 解密失败时抛出
     */
    private String decrypt(String ciphertext) throws Exception {
        // 获取密钥
        SecretKey key = getSecretKey();

        // 解码Base64
        byte[] decoded = Base64.getUrlDecoder().decode(ciphertext);

        // 分离IV和密文
        ByteBuffer buffer = ByteBuffer.wrap(decoded);
        byte[] iv = new byte[GCM_IV_LENGTH];
        buffer.get(iv);
        byte[] ciphertextBytes = new byte[buffer.remaining()];
        buffer.get(ciphertextBytes);

        // 初始化解密器
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        // 解密数据
        byte[] plaintext = cipher.doFinal(ciphertextBytes);

        return new String(plaintext, StandardCharsets.UTF_8);
    }

    /**
     * 获取加密密钥
     * 使用配置文件中的密钥，如果密钥长度不足256位，则进行哈希处理
     *
     * @return SecretKey
     */
    private SecretKey getSecretKey() {
        String secretKey = tokenProperties.getSecretKey();
        if (secretKey == null || secretKey.isEmpty()) {
            throw new IllegalStateException("email.login.token.secret-key 配置未设置");
        }

        // 确保密钥至少256位（32字节）
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            // 如果密钥长度不足，重复填充
            byte[] paddedKey = new byte[32];
            for (int i = 0; i < paddedKey.length; i++) {
                paddedKey[i] = keyBytes[i % keyBytes.length];
            }
            keyBytes = paddedKey;
        } else if (keyBytes.length > 32) {
            // 如果密钥过长，截取前32字节
            byte[] truncatedKey = new byte[32];
            System.arraycopy(keyBytes, 0, truncatedKey, 0, 32);
            keyBytes = truncatedKey;
        }

        return new SecretKeySpec(keyBytes, "AES");
    }
}
