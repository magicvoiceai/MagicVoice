package com.smart.serve.mapper;

import com.smart.serve.entity.UserAsset;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户资产Mapper接口
 */
@Mapper
public interface UserAssetMapper {

    /**
     * 插入用户资产
     * @param userAsset 用户资产实体
     * @return 影响行数
     */
    int insert(UserAsset userAsset);

    /**
     * 根据 SHA256 查询资产
     * @param sha256 SHA256 哈希值
     * @return 用户资产实体
     */
    UserAsset findBySha256(String sha256);

    /**
     * 根据 SHA256 和用户 ID 查询资产
     * @param sha256 SHA256 哈希值
     * @param userId 用户 ID
     * @return 用户资产实体
     */
    UserAsset findBySha256AndUserId(String sha256, Long userId);

    /**
     * 根据 ID 查询资产
     * @param id 资产 ID
     * @return 用户资产实体
     */
    UserAsset findById(Long id);

    /**
     * 根据 ID 删除资产
     * @param id 资产 ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
