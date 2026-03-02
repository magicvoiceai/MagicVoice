package com.smart.serve.mapper;

import com.smart.serve.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {

    /**
     * 根据邮箱查询用户
     * @param email 用户邮箱
     * @return 用户实体
     */
    User findByEmail(String email);

    /**
     * 创建新用户
     * @param user 用户实体
     * @return 影响行数
     */
    int insert(User user);

    /**
     * 更新用户积分
     * @param id 用户ID
     * @param credits 积分值
     * @return 影响行数
     */
    int updateCredits(Long id, Integer credits);

    /**
     * 更新用户等级
     * @param id 用户ID
     * @param userLevel 用户等级
     * @return 影响行数
     */
    int updateUserLevel(Long id, Integer userLevel);

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户实体
     */
    User findById(Long id);

    /**
     * 更新最后登录时间
     * @param id 用户ID
     * @return 影响行数
     */
    int updateLastLoginAt(Long id);

    /**
     * 根据注册IP统计用户数量
     * @param ip 注册IP
     * @return 用户数量
     */
    int countByRegisterIp(String ip);
}
