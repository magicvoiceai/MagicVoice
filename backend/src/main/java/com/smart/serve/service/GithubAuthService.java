package com.smart.serve.service;

import com.smart.serve.dto.LoginResponse;
import com.smart.serve.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GitHub 认证服务 - 处理与 GitHub API 的交互
 */
@Service
public class GithubAuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GithubAuthService.class);

    @Value("${github.client-id}")
    private String clientId;

    @Value("${github.client-secret}")
    private String clientSecret;

    @Value("${github.proxy.host:}")
    private String proxyHost;

    @Value("${github.proxy.port:}")
    private String proxyPort;

    @Autowired
    private UserService userService;

    private RestTemplate getRestTemplate() {
        if (proxyHost != null && !proxyHost.isEmpty() && proxyPort != null && !proxyPort.isEmpty()) {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyHost, Integer.parseInt(proxyPort)));
            factory.setProxy(proxy);
            LOGGER.info("GitHub 认证使用代理: {}:{}", proxyHost, proxyPort);
            return new RestTemplate(factory);
        }
        return new RestTemplate();
    }

    /**
     * 使用 code 换取 GitHub 用户信息并完成登录/注册
     *
     * @param code GitHub 授权码
     * @param ip 注册IP
     * @return 登录响应
     */
    public User authenticateWithGithub(String code, String ip) {
        RestTemplate restTemplate = getRestTemplate();

        // 1. 获取 access_token
        String tokenUrl = "https://github.com/login/oauth/access_token";
        Map<String, String> params = new HashMap<>();
        params.put("client_id", clientId);
        params.put("client_secret", clientSecret);
        params.put("code", code);

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(params, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, entity, Map.class);
        Map<String, Object> body = response.getBody();

        if (body == null || body.get("access_token") == null) {
            LOGGER.error("获取 GitHub access_token 失败: {}", body);
            throw new RuntimeException("获取 GitHub access_token 失败");
        }

        String accessToken = (String) body.get("access_token");

        // 2. 获取用户信息
        String userUrl = "https://api.github.com/user";
        HttpHeaders userHeaders = new HttpHeaders();
        userHeaders.setBearerAuth(accessToken);
        HttpEntity<Void> userEntity = new HttpEntity<>(userHeaders);

        ResponseEntity<Map> userResponse = restTemplate.exchange(userUrl, HttpMethod.GET, userEntity, Map.class);
        Map<String, Object> userInfo = userResponse.getBody();

        if (userInfo == null) {
            throw new RuntimeException("获取 GitHub 用户信息失败");
        }

        String login = (String) userInfo.get("login");
        String email = (String) userInfo.get("email");
        String avatarUrl = (String) userInfo.get("avatar_url");

        // 3. 如果 email 为空，尝试通过专门的 emails 接口获取
        if (email == null || email.isEmpty()) {
            email = getGithubEmail(restTemplate, accessToken);
        }

        if (email == null || email.isEmpty()) {
            throw new RuntimeException("无法获取 GitHub 用户的邮箱地址，请确保 GitHub 账号已绑定并验证邮箱");
        }

        LOGGER.info("GitHub 登录成功 - 邮箱: {}, 用户名: {}", email, login);

        // 4. 查询或创建用户
        User user = userService.findByEmail(email);
        if (user == null) {
            user = userService.createUser(email, login, avatarUrl, ip);
            LOGGER.info("新用户通过 GitHub 注册成功 - 邮箱: {}", email);
        }

        return user;
    }

    private String getGithubEmail(RestTemplate restTemplate, String accessToken) {
        try {
            String emailsUrl = "https://api.github.com/user/emails";
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<List> response = restTemplate.exchange(emailsUrl, HttpMethod.GET, entity, List.class);
            List<Map<String, Object>> emails = response.getBody();

            if (emails != null) {
                // 优先找主邮箱且已验证的
                for (Map<String, Object> emailObj : emails) {
                    if (Boolean.TRUE.equals(emailObj.get("primary")) && Boolean.TRUE.equals(emailObj.get("verified"))) {
                        return (String) emailObj.get("email");
                    }
                }
                // 退而求其次，找任何一个已验证的
                for (Map<String, Object> emailObj : emails) {
                    if (Boolean.TRUE.equals(emailObj.get("verified"))) {
                        return (String) emailObj.get("email");
                    }
                }
                // 实在不行，拿第一个
                if (!emails.isEmpty()) {
                    return (String) emails.get(0).get("email");
                }
            }
        } catch (Exception e) {
            LOGGER.error("获取 GitHub 用户邮箱列表失败", e);
        }
        return null;
    }
}
