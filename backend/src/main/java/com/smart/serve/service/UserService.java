package com.smart.serve.service;

import com.smart.serve.entity.CreditLog;
import com.smart.serve.entity.Order;
import com.smart.serve.entity.User;
import com.smart.serve.mapper.CreditLogMapper;
import com.smart.serve.mapper.OrderMapper;
import com.smart.serve.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务类
 */
@Service
public class UserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private static final int DEFAULT_CREDITS = 300;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CreditLogMapper creditLogMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private EmailService emailService;

    /**
     * 根据邮箱查询用户
     * @param email 用户邮箱
     * @return 用户实体，不存在返回null
     */
    public User findByEmail(String email) {
        return userMapper.findByEmail(email);
    }

    /**
     * 创建新用户（默认300积分）
     * @param email 用户邮箱
     * @param username 用户名
     * @param picture 头像URL
     * @param ip 注册IP
     * @return 创建的用户实体
     */
    @org.springframework.transaction.annotation.Transactional
    public User createUser(String email, String username, String picture, String ip) {
        LOGGER.info("创建新用户: {}, 初始积分: {}, 注册IP: {}", email, DEFAULT_CREDITS, ip);

        // 校验同一个IP注册数量
        if (ip != null && !ip.isEmpty()) {
            int count = userMapper.countByRegisterIp(ip);
            if (count >= 3) {
                LOGGER.warn("注册失败：该 IP [{}] 注册用户数已达上限", ip);
                throw new RuntimeException("该 IP 注册用户数已达上限");
            }
        }

        User user = new User(email, username, DEFAULT_CREDITS);
        user.setPicture(picture);
        user.setRegisterIp(ip);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);

        // 记录信用点变动
        CreditLog creditLog = new CreditLog(user.getId(), DEFAULT_CREDITS, DEFAULT_CREDITS, "New user registration bonus");
        creditLogMapper.insert(creditLog);

        // 发送系统通知（异步或异常捕获，以免影响主流程）
        try {
            String subject = "新用户注册通知: " + email;
            String content = String.format(
                    "新用户已注册。<br>邮箱: %s<br>用户名: %s<br>注册IP: %s<br>注册时间: %s",
                    email, username, ip, LocalDateTime.now()
            );
            emailService.sendSystemNotification(subject, content);
        } catch (Exception e) {
            LOGGER.error("发送新用户注册通知失败: {}", e.getMessage(), e);
        }

        return user;
    }

    /**
     * 根据邮箱获取或创建用户
     * @param email 用户邮箱
     * @param username 用户名
     * @param picture 头像URL
     * @param ip 注册IP（仅在创建新用户时使用）
     * @return 用户实体
     */
    public User getOrCreateUser(String email, String username, String picture, String ip) {
        User user = findByEmail(email);
        if (user == null) {
            user = createUser(email, username, picture, ip);
        }
        return user;
    }

    /**
     * 更新用户积分（带原因记录）
     * @param userId 用户ID
     * @param credits 新积分值
     * @param reason 变动原因
     * @return 是否更新成功
     */
    @org.springframework.transaction.annotation.Transactional
    public boolean updateCredits(Long userId, Integer credits, String reason) {
        LOGGER.info("更新用户 {} 积分: {}, 原因: {}", userId, credits, reason);
        User user = findByUserId(userId);
        if (user == null) {
            return false;
        }
        int oldCredits = user.getCredits();
        int changeAmount = credits - oldCredits;

        if (userMapper.updateCredits(userId, credits) > 0) {
            CreditLog creditLog = new CreditLog(userId, changeAmount, credits, reason);
            creditLogMapper.insert(creditLog);
            return true;
        }
        return false;
    }

    /**
     * 增加用户积分
     * @param userId 用户ID
     * @param amount 增加的积分数量（可为负数表示扣减）
     * @param reason 变动原因
     * @return 是否更新成功
     */
    @org.springframework.transaction.annotation.Transactional
    public boolean addCredits(Long userId, int amount, String reason) {
        User user = findByUserId(userId);
        if (user == null) {
            return false;
        }
        int newCredits = user.getCredits() + amount;
        if (newCredits < 0) {
            newCredits = 0; // 积分不能为负数
        }
        return updateCredits(userId, newCredits, reason);
    }

    /**
     * 根据ID查询用户
     * @param userId 用户ID
     * @return 用户实体
     */
    public User findByUserId(Long userId) {
        return userMapper.findById(userId);
    }

    /**
     * 更新最后登录时间
     * @param userId 用户ID
     * @return 是否更新成功
     */
    public boolean updateLastLoginAt(Long userId) {
        return userMapper.updateLastLoginAt(userId) > 0;
    }

    /**
     * 获取用户信用点变动记录
     * @param userId 用户ID
     * @param page 页码（从1开始）
     * @param limit 每页数量
     * @return 记录列表
     */
    public List<CreditLog> getCreditLogs(Long userId, int page, int limit) {
        int offset = (page - 1) * limit;
        return creditLogMapper.findByUserId(userId, offset, limit);
    }

    /**
     * 获取用户信用点记录总数
     * @param userId 用户ID
     * @return 总数
     */
    public int getCreditLogCount(Long userId) {
        return creditLogMapper.countByUserId(userId);
    }

    /**
     * 获取用户订单记录
     * @param userId 用户ID
     * @param page 页码（从1开始）
     * @param limit 每页数量
     * @return 记录列表
     */
    public List<Order> getUserOrders(Long userId, int page, int limit) {
        int offset = (page - 1) * limit;
        return orderMapper.findByUserIdWithPaging(userId, offset, limit);
    }

    /**
     * 获取用户订单记录总数
     * @param userId 用户ID
     * @return 总数
     */
    public int getUserOrderCount(Long userId) {
        return orderMapper.countByUserId(userId);
    }

    /**
     * 用户充值
     * @param userId 用户ID
     * @param amount 充值金额（对应的积分数）
     * @return 是否充值成功
     */
    @org.springframework.transaction.annotation.Transactional
    public boolean recharge(Long userId, int amount) {
        if (amount <= 0) {
            return false;
        }
        User user = findByUserId(userId);
        if (user == null) {
            return false;
        }

        // 升级VIP逻辑：如果用户当前不是VIP，则升级为VIP
        boolean upgraded = false;
        if (user.getUserLevel() == null || user.getUserLevel() == 0) {
            user.setUserLevel(1); // 升级为VIP
            userMapper.updateUserLevel(userId, 1);
            upgraded = true;
            LOGGER.info("用户 {} 充值成功，升级为 VIP", userId);
        }

        // 增加积分
        String reason = "User recharge" + (upgraded ? " (VIP Upgrade)" : "");
        return addCredits(userId, amount, reason);
    }
}
