package com.smart.serve.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 用户上下文工具类 - 从请求中获取当前登录用户信息
 */
public class UserContext {

    /**
     * 获取当前线程请求的 User ID
     * @return 用户 ID，如果未登录返回 null
     */
    public static Long getCurrentUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            return getUserId(attributes.getRequest());
        }
        return null;
    }

    /**
     * 获取当前用户的 ID
     * @param request HTTP 请求
     * @return 用户 ID，如果未登录返回 null
     */
    public static Long getUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId instanceof Long) {
            return (Long) userId;
        }
        if (userId instanceof String) {
            try {
                return Long.parseLong((String) userId);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }
        return null;
    }

    /**
     * 获取当前用户的邮箱
     * @param request HTTP 请求
     * @return 用户邮箱，如果未登录返回 null
     */
    public static String getEmail(HttpServletRequest request) {
        return (String) request.getAttribute("userEmail");
    }

    /**
     * 获取当前用户的用户名
     * @param request HTTP 请求
     * @return 用户名，如果未登录返回 null
     */
    public static String getName(HttpServletRequest request) {
        return (String) request.getAttribute("userName");
    }

    /**
     * 检查用户是否已登录
     * @param request HTTP 请求
     * @return true 如果已登录
     */
    public static boolean isAuthenticated(HttpServletRequest request) {
        return request.getAttribute("userEmail") != null;
    }
}
