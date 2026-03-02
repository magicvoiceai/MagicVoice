package com.smart.serve.controller;

import com.smart.serve.entity.CreditLog;
import com.smart.serve.entity.Order;
import com.smart.serve.entity.User;
import com.smart.serve.service.UserService;
import com.smart.serve.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器 - 演示如何获取当前登录用户信息
 * 所有接口都需要通过 LoginFilter 认证
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    /**
     * 获取当前用户信息
     * 需要在 cookie 中携带 smart_serve_token
     */
    @GetMapping("/info")
    public Map<String, Object> getUserInfo(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();

        String email = UserContext.getEmail(request);
        String name = UserContext.getName(request);

        if (email == null) {
            LOGGER.warn("获取用户信息失败：用户未登录");
            result.put("error", "用户未登录");
            return result;
        }

        LOGGER.info("获取用户信息成功: {}", email);
        result.put("email", email);
        result.put("name", name);
        result.put("authenticated", true);

        return result;
    }

    /**
     * 检查登录状态
     */
    @GetMapping("/check")
    public Map<String, Object> checkAuth(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        result.put("authenticated", UserContext.isAuthenticated(request));

        if (UserContext.isAuthenticated(request)) {
            result.put("email", UserContext.getEmail(request));
            result.put("name", UserContext.getName(request));
        }

        return result;
    }

    /**
     * 获取当前用户的积分
     */
    @GetMapping("/credits")
    public Map<String, Object> getCredits(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();

        Long userId = UserContext.getUserId(request);

        if (userId == null) {
            LOGGER.warn("获取用户积分失败：用户未登录");
            result.put("error", "用户未登录");
            return result;
        }

        var user = userService.findByUserId(userId);
        if (user == null) {
            LOGGER.error("获取用户积分失败：用户 ID {} 不存在", userId);
            result.put("error", "用户不存在");
            return result;
        }

        LOGGER.info("用户 {} 当前积分: {}", userId, user.getCredits());
        result.put("credits", user.getCredits());
        return result;
    }

    /**
     * 获取用户详细资料（包含注册时间和最后登录时间）
     */
    @GetMapping("/profile")
    public Map<String, Object> getUserProfile(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();

        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            LOGGER.warn("获取用户资料失败：用户未登录");
            result.put("error", "用户未登录");
            return result;
        }

        User user = userService.findByUserId(userId);
        if (user == null) {
            LOGGER.error("获取用户资料失败：用户 ID {} 不存在", userId);
            result.put("error", "用户不存在");
            return result;
        }

        LOGGER.info("获取用户 {} 详细资料", userId);
        result.put("id", user.getId());
        result.put("email", user.getEmail());
        result.put("username", user.getUsername());
        result.put("credits", user.getCredits());
        result.put("userLevel", user.getUserLevel());
        result.put("picture", user.getPicture());
        result.put("createdAt", user.getCreatedAt());
        result.put("lastLoginAt", user.getLastLoginAt());
        result.put("authenticated", true);

        return result;
    }

    /**
     * 获取用户信用点变动记录
     */
    @GetMapping("/credits/logs")
    public Map<String, Object> getCreditLogs(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Map<String, Object> result = new HashMap<>();

        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            LOGGER.warn("获取信用点记录失败：用户未登录");
            result.put("error", "用户未登录");
            return result;
        }

        List<CreditLog> logs = userService.getCreditLogs(userId, page, limit);
        int total = userService.getCreditLogCount(userId);

        result.put("logs", logs);
        result.put("total", total);
        result.put("page", page);
        result.put("limit", limit);

        return result;
    }

    /**
     * 获取用户订单记录
     */
    @GetMapping("/orders")
    public Map<String, Object> getUserOrders(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Map<String, Object> result = new HashMap<>();

        Long userId = UserContext.getUserId(request);
        if (userId == null) {
            LOGGER.warn("获取订单记录失败：用户未登录");
            result.put("error", "用户未登录");
            return result;
        }

        List<Order> orders = userService.getUserOrders(userId, page, limit);
        int total = userService.getUserOrderCount(userId);

        result.put("list", orders);
        result.put("total", total);
        result.put("page", page);
        result.put("limit", limit);

        return result;
    }

    /**
     * 用户充值
     * @param request 包含amount的Map
     * @param httpRequest HttpServletRequest
     * @return 充值结果
     */
    @PostMapping("/recharge")
    public ResponseEntity<?> recharge(@RequestBody Map<String, Integer> request, HttpServletRequest httpRequest) {
        Long userId = UserContext.getUserId(httpRequest);
        if (userId == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        Integer amount = request.get("amount");
        if (amount == null || amount <= 0) {
            return ResponseEntity.badRequest().body("Invalid amount");
        }

        boolean success = userService.recharge(userId, amount);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "充值成功");
            
            // 获取最新用户信息以返回最新积分和等级
            User user = userService.findByUserId(userId);
            result.put("credits", user.getCredits());
            result.put("userLevel", user.getUserLevel());
            
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body("充值失败");
        }
    }
}
