package com.smart.serve.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {

        CorsConfiguration config = new CorsConfiguration();

        // ⭐ 允许携带 cookie / token
        config.setAllowCredentials(true);

        // ⭐ 允许的域名
//        config.addAllowedOriginPattern("*");   // ← 推荐用 pattern，不要 addAllowedOrigin

        if (allowedOrigins != null && !allowedOrigins.isEmpty()) {
            for (String origin : allowedOrigins.split(",")) {
                config.addAllowedOriginPattern(origin.trim());
            }
        }

        // ⭐ 允许所有 header
        config.addAllowedHeader("*");

        // ⭐ 允许所有方法
        config.addAllowedMethod("*");

        // ⭐ 缓存预检请求 1 小时
        config.setMaxAge(3600L);


        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        // ⭐ 所有接口生效
        source.registerCorsConfiguration("/**", config);

        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        // 这样无论 LoginFilter 是否拦截，CORS 头都会先被加上。
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);

        return bean;
    }
}
