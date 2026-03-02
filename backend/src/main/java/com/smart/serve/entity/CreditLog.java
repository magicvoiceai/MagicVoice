package com.smart.serve.entity;

import java.time.LocalDateTime;

/**
 * 信用点变动记录实体
 */
public class CreditLog {
    private Long id;
    private Long userId;
    private Integer changeAmount;
    private Integer balanceAfter;
    private String reason;
    private LocalDateTime createdAt;

    public CreditLog() {}

    public CreditLog(Long userId, Integer changeAmount, Integer balanceAfter, String reason) {
        this.userId = userId;
        this.changeAmount = changeAmount;
        this.balanceAfter = balanceAfter;
        this.reason = reason;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(Integer changeAmount) {
        this.changeAmount = changeAmount;
    }

    public Integer getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(Integer balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
