package com.smart.serve.service;

import com.smart.serve.dto.LoginResponse;
import com.smart.serve.entity.User;
import com.smart.serve.util.JwtUtil;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Date;
import java.util.UUID;

/**
 * Google认证服务 - 验证Google ID Token并生成JWT
 */
@Service
public class GoogleAuthService {

    @Value("${google.client-id}")
    private String googleClientId;

    @Value("${google.proxy.host:}")
    private String proxyHost;

    @Value("${google.proxy.port:}")
    private String proxyPort;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 验证Google ID Token并返回登录响应
     * @param idToken Google ID Token
     * @param ip 注册IP
     * @return LoginResponse 包含JWT和用户信息
     * @throws GeneralSecurityException 验证失败时抛出
     */
    public LoginResponse authenticateWithGoogle(String idToken, String ip) throws GeneralSecurityException, IOException {
        // 创建带代理的 HttpTransport
        NetHttpTransport transport;
        if (proxyHost != null && !proxyHost.isEmpty() && proxyPort != null && !proxyPort.isEmpty()) {
            Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyHost, Integer.parseInt(proxyPort)));
            transport = new NetHttpTransport.Builder().setProxy(proxy).build();
            System.out.println("使用代理: " + proxyHost + ":" + proxyPort);
        } else {
            transport = new NetHttpTransport();
        }

        // 创建Google Token验证器
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                transport,
                new GsonFactory()
        ).setAudience(java.util.Collections.singletonList(googleClientId))
         .build();

        // 验证ID Token
        GoogleIdToken googleIdToken = verifier.verify(idToken);
        if (googleIdToken == null) {
            throw new GeneralSecurityException("无效的Google ID Token");
        }

        // 获取用户信息
        GoogleIdToken.Payload payload = googleIdToken.getPayload();
        String email = payload.getEmail();
        String name = (String) payload.get("name");
        String pictureUrl = (String) payload.get("picture");

        System.out.println("Google登录成功 - 邮箱: " + email + ", 用户名: " + name);

        // 查询或创建用户
        User user = userService.findByEmail(email);
        boolean isNewUser = false;
        if (user == null) {
            // 新用户，创建并给默认积分
            isNewUser = true;
            user = userService.createUser(
                    email,
                    name != null ? name : email.split("@")[0],
                    pictureUrl,
                    ip
            );
            System.out.println("新用户注册成功，默认积分: " + user.getCredits());
        }


        // 生成JWT Token
        String jwtToken = jwtUtil.generateToken(email, user.getUsername(), user.getId());

        // 返回登录响应（包含积分信息）
        return new LoginResponse(
                jwtToken,
                user.getUsername(),
                email,
                "登录成功",
                user.getCredits(),
                isNewUser,
                user.getUserLevel()
        );
    }

}
