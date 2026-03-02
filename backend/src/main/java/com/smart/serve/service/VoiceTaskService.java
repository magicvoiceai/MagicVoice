package com.smart.serve.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.smart.serve.dto.PageResponse;
import com.smart.serve.entity.VoiceTask;
import com.smart.serve.mapper.VoiceTaskMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VoiceTaskService {
    private static final Logger LOGGER = LoggerFactory.getLogger(VoiceTaskService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private VoiceTaskMapper voiceTaskMapper;

    @Transactional
    public VoiceTask createTask(Long userId, String taskType, Object requestParams, Integer priority) {
        return createTask(userId, taskType, requestParams, priority, null);
    }

    @Transactional
    public VoiceTask createTask(Long userId, String taskType, Object requestParams, Integer priority, Long modelId) {
        return createTask(userId, taskType, requestParams, priority, modelId, 0);
    }

    @Transactional
    public VoiceTask createTask(Long userId, String taskType, Object requestParams, Integer priority, Long modelId, Integer creditsUsed) {
        VoiceTask task = new VoiceTask();
        task.setUserId(userId);
        task.setModelId(modelId);
        task.setTaskType(taskType);
        task.setStatus("PENDING");
        task.setPriority(priority != null ? priority : 0);
        task.setRetryCount(0);
        task.setMaxRetries(1);
        task.setCreditsUsed(creditsUsed != null ? creditsUsed : 0);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        try {
            // 1. 初始化 ObjectMapper
            ObjectMapper oMapper = new ObjectMapper();
            // 2. 设置命名策略为蛇形命名 (snake_case)
            oMapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
            task.setRequestParams(oMapper.writeValueAsString(requestParams));
        } catch (JsonProcessingException e) {
            LOGGER.error("序列化任务参数失败", e);
            throw new RuntimeException("序列化任务参数失败", e);
        }
        voiceTaskMapper.insert(task);
        return task;
    }

    public VoiceTask getTask(Long id) {
        return voiceTaskMapper.findById(id);
    }

    public List<VoiceTask> getPendingTasks(int limit) {
        return voiceTaskMapper.findPendingTasks(limit);
    }

    public PageResponse<VoiceTask> getTasks(Long userId, String status, int page, int size) {
        int offset = (page - 1) * size;
        List<VoiceTask> tasks = voiceTaskMapper.findByStatusAndPage(userId, status, offset, size);
        long total = voiceTaskMapper.countByStatus(userId, status);
        return new PageResponse<>(total, tasks);
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        voiceTaskMapper.updateStatus(id, status);
    }

    @Transactional
    public void completeTask(Long id, Long assetId) {
        voiceTaskMapper.updateResult(id, assetId, "COMPLETED");
    }

    @Transactional
    public void completeTask(Long id, Long assetId, Integer creditsUsed) {
        voiceTaskMapper.updateResultWithCredits(id, assetId, "COMPLETED", creditsUsed);
    }

    public boolean hasActiveTask(Long userId) {
        return voiceTaskMapper.countActiveTasks(userId) > 0;
    }

    public int calculateRequiredCredits(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        // 按5个字1秒来换算，1秒音频扣除1个信用点
        return (int) Math.ceil(text.length() / 5.0);
    }

    @Transactional
    public void failTask(Long id, String errorMessage) {
        VoiceTask task = voiceTaskMapper.findById(id);
        if (task != null && task.getRetryCount() < task.getMaxRetries()) {
            int newRetryCount = task.getRetryCount() + 1;
            LOGGER.info("任务 {} 失败，正在重试 ({} / {})", id, newRetryCount, task.getMaxRetries());
            voiceTaskMapper.updateError(id, errorMessage, "PENDING", newRetryCount);
        } else {
            LOGGER.error("任务 {} 失败并达到最大重试次数", id);
            voiceTaskMapper.updateError(id, errorMessage, "FAILED", task != null ? task.getRetryCount() : 0);
        }
    }
}
