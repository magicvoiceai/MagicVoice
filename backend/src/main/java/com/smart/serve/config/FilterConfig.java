package com.smart.serve.config;

import com.smart.serve.filter.LoginFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 过滤器配置类 - 注册 LoginFilter 并从配置文件读取允许通过的 URI
 */
@Configuration
public class FilterConfig {

    @Autowired
    private LoginFilter loginFilter;

    @Value("${auth.filter.allowed-uris}")
    private String allowedUrisConfig;

    @Bean
    public FilterRegistrationBean<LoginFilter> loginFilterRegistration() {
        FilterRegistrationBean<LoginFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(loginFilter);

        // 拦截所有请求
        registration.addUrlPatterns("/*");

        // 设置过滤器顺序（值越小优先级越高）
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE+1);

        // 从配置文件读取允许通过的 URI
        Set<String> allowedUris = parseAllowedUris(allowedUrisConfig);
        loginFilter.setAllowedUris(allowedUris);

        return registration;
    }

    /**
     * 解析配置文件中的 URI 列表
     * @param config 配置字符串，逗号分隔
     * @return URI 集合
     */
    private Set<String> parseAllowedUris(String config) {
        Set<String> uris = new HashSet<>();
        if (config != null && !config.isEmpty()) {
            List<String> list = Arrays.asList(config.split(","));
            for (String uri : list) {
                String trimmed = uri.trim();
                if (!trimmed.isEmpty()) {
                    uris.add(trimmed);
                }
            }
        }
        return uris;
    }
}
