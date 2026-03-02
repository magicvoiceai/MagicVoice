package com.smart.serve.filter;

import com.smart.serve.constants.Cont;
import com.smart.serve.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 登录过滤器 - 从请求 cookie 中获取 smart_serve_token 来校验用户身份
 * 支持动态配置允许通过的 URI
 */
@Component
public class LoginFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    // 允许通过的 URI 集合（可在运行时动态修改）
    private final Set<String> allowedUris = new HashSet<>();

    /**
     * 添加允许通过的 URI
     * @param uri URI 路径
     */
    public void addAllowedUri(String uri) {
        allowedUris.add(uri);
    }

    /**
     * 移除允许通过的 URI
     * @param uri URI 路径
     */
    public void removeAllowedUri(String uri) {
        allowedUris.remove(uri);
    }

    /**
     * 批量设置允许通过的 URI
     * @param uris URI 路径集合
     */
    public void setAllowedUris(Set<String> uris) {
        allowedUris.clear();
        allowedUris.addAll(uris);
    }

    /**
     * 获取当前允许通过的 URI 集合
     * @return URI 集合
     * @return URI 集合（不可修改）
     */
    public Set<String> getAllowedUris() {
        return Collections.unmodifiableSet(allowedUris);
    }

    /**
     * 检查 URI 是否在允许列表中
     * @param uri URI 路径
     * @return true 如果允许通过
     */
    private boolean isAllowedUri(String uri) {
        // 检查完全匹配
        if (allowedUris.contains(uri)) {
            return true;
        }

        // 检查前缀匹配（例如 /api/public/**）
        for (String allowedUri : allowedUris) {
            if (allowedUri.endsWith("/**")) {
                String prefix = allowedUri.substring(0, allowedUri.length() - 3);
                if (uri.equals(prefix) || uri.startsWith(prefix + "/")) {
                    return true;
                }
            }
            // 检查中间包含通配符的情况（例如 /api/voice/models/*/cover）
            else if (allowedUri.contains("/*")) {
                String pattern = allowedUri.replace("/*", "/[^/]+");
                if (uri.matches(pattern)) {
                    return true;
                }
            }
            // 检查末尾单通配符匹配（例如 /api/auth/*）
            else if (allowedUri.endsWith("/*")) {
                String prefix = allowedUri.substring(0, allowedUri.length() - 2);
                if (uri.startsWith(prefix + "/") && !uri.substring(prefix.length() + 1).contains("/")) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 【关键修改】如果是 OPTIONS 请求，直接放行，不进行登录检查
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String requestUri = request.getRequestURI();

        // 检查是否在允许列表中
        if (isAllowedUri(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 从 cookie 中获取 token
        String token = getTokenFromCookie(request);

        if (token == null || token.isEmpty()) {
            LOGGER.warn("请求 Cookies 中缺少 Token, URI: {}", requestUri);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"未提供认证token\"}");
            return;
        }

        // 验证 token
        if (!jwtUtil.validateToken(token)) {
            LOGGER.warn("Token 无效或已过期: {}", token);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"token无效或已过期\"}");
            return;
        }

        // Token 有效，将用户信息放入 request attribute
        String email = jwtUtil.getEmailFromToken(token);
        String name = jwtUtil.getNameFromToken(token);
        Long userId = jwtUtil.getUserIdFromToken(token);

        // 检查是否需要刷新 Token (离过期不足 20 分钟)
        if (jwtUtil.shouldRefresh(token)) {
            String newToken = jwtUtil.generateToken(email, name, userId);
            ResponseCookie cookie = ResponseCookie.from(Cont.TOKEN_COOKIE_NAME, newToken)
                    .httpOnly(true)
                    .secure(false) // 根据环境配置，目前 AuthController 也是 false
                    .path("/")
                    .maxAge(36000) // 10小时有效期
                    .sameSite("Lax")
                    .build();
            httpResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            LOGGER.info("用户 Token 已刷新: {}", email);
        }

        // 使用包装器将用户信息添加到请求中
        UserRequestWrapper wrappedRequest = new UserRequestWrapper(request, email, name, userId);
        filterChain.doFilter(wrappedRequest, response);
    }

    /**
     * 从 Cookie 中获取 token
     */
    private String getTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (Cont.TOKEN_COOKIE_NAME.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    /**
     * 请求包装器 - 用于将用户信息添加到请求属性中
     */
    public static class UserRequestWrapper extends HttpServletRequestWrapper {
        private final String email;
        private final String name;
        private final Long userId;

        public UserRequestWrapper(HttpServletRequest request, String email, String name, Long userId) {
            super(request);
            this.email = email;
            this.name = name;
            this.userId = userId;
        }

        @Override
        public Object getAttribute(String name) {
            if ("userEmail".equals(name)) {
                return email;
            } else if ("userName".equals(name)) {
                return this.name;
            } else if ("userId".equals(name)) {
                return userId;
            }
            return super.getAttribute(name);
        }
    }
}
