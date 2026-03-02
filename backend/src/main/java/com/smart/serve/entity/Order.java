package com.smart.serve.entity;

import java.time.LocalDateTime;

/**
 * 订单实体类
 */
public class Order {
    private Long id;
    private Long userId;
    private Long productId;
    private String creemCheckoutId;
    private String creemOrderId;
    private Integer amount;
    private String currency;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Order() {}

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

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getCreemCheckoutId() {
        return creemCheckoutId;
    }

    public void setCreemCheckoutId(String creemCheckoutId) {
        this.creemCheckoutId = creemCheckoutId;
    }

    public String getCreemOrderId() {
        return creemOrderId;
    }

    public void setCreemOrderId(String creemOrderId) {
        this.creemOrderId = creemOrderId;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
