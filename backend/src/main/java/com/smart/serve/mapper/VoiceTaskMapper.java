package com.smart.serve.mapper;

import com.smart.serve.entity.VoiceTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoiceTaskMapper {

    void insert(VoiceTask task);

    VoiceTask findById(Long id);

    void updateStatus(@Param("id") Long id, @Param("status") String status);

    void updateResult(@Param("id") Long id, @Param("resultAssetId") Long resultAssetId, @Param("status") String status);

    void updateResultWithCredits(@Param("id") Long id, @Param("resultAssetId") Long resultAssetId, @Param("status") String status, @Param("creditsUsed") Integer creditsUsed);

    void updateError(@Param("id") Long id, @Param("errorMessage") String errorMessage, @Param("status") String status, @Param("retryCount") Integer retryCount);

    List<VoiceTask> findPendingTasks(@Param("limit") int limit);

    List<VoiceTask> findByStatusAndPage(@Param("userId") Long userId, @Param("status") String status, @Param("offset") int offset, @Param("limit") int limit);

    long countByStatus(@Param("userId") Long userId, @Param("status") String status);

    long countActiveTasks(@Param("userId") Long userId);
}
