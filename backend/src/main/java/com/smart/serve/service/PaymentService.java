package com.smart.serve.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.serve.entity.CreditLog;
import com.smart.serve.entity.Order;
import com.smart.serve.entity.Product;
import com.smart.serve.entity.User;
import com.smart.serve.mapper.CreditLogMapper;
import com.smart.serve.mapper.OrderMapper;
import com.smart.serve.mapper.ProductMapper;
import com.smart.serve.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Value("${creem.api.key}")
    private String creemApiKey;

    @Value("${creem.webhook.secret}")
    private String creemWebhookSecret;

    @Value("${creem.api.url:https://api.creem.io/v1}")
    private String creemApiUrl;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CreditLogMapper creditLogMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> createCheckout(Long userId, String productId, String successUrl) {
        Product product = productMapper.findByCreemProductId(productId);
        if (product == null) {
            throw new RuntimeException("Product not found: " + productId);
        }

        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        // Create local order (Pending)
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(product.getId());
        order.setAmount(product.getPrice());
        order.setCurrency(product.getCurrency());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        // creemCheckoutId will be updated after API call
        order.setCreemCheckoutId("TEMP_" + System.currentTimeMillis()); // Temporary, usually should insert after
        orderMapper.insert(order);

        // Call Creem API
        String url = creemApiUrl + "/checkouts";
        Map<String, Object> body = new HashMap<>();
        body.put("product_id", productId);
        body.put("success_url", successUrl);
        
        Map<String, String> customer = new HashMap<>();
        customer.put("email", user.getEmail());
        body.put("customer", customer);

        // Add metadata for tracking
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("order_id", order.getId());
        metadata.put("user_id", userId);
        body.put("metadata", metadata);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", creemApiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            Map<String, Object> response = restTemplate.postForObject(url, entity, Map.class);
            if (response != null && response.containsKey("checkout_url")) {
                String checkoutId = (String) response.get("id");
                order.setCreemCheckoutId(checkoutId);
                orderMapper.updateCreemCheckoutId(order.getId(), checkoutId);
                return response;
            } else {
                throw new RuntimeException("Failed to create checkout session");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error communicating with Creem API: " + e.getMessage());
        }
    }

    @Transactional
    public void handleWebhook(String signature, String payload) {
        logger.info("收到 Webhook: signature={}, payload={}", signature, payload);

        if (!verifySignature(payload, signature)) {
            logger.error("Webhook 签名验证失败");
            throw new RuntimeException("Invalid signature");
        }

        try {
            JsonNode root = objectMapper.readTree(payload);
            String eventType = root.path("eventType").asText();
            
            if ("checkout.completed".equals(eventType)) {
                JsonNode object = root.path("object");
                
                // Get Creem Order ID
                String creemOrderId = object.path("order_id").asText(); 
                if (creemOrderId == null || creemOrderId.isEmpty()) {
                     if (object.has("order")) {
                         creemOrderId = object.path("order").path("id").asText();
                     }
                }

                // Get Local Order ID from metadata
                JsonNode metadata = object.path("metadata");
                long localOrderId = 0;
                if (metadata.has("order_id")) {
                    localOrderId = metadata.path("order_id").asLong();
                } else {
                    logger.warn("收到 Webhook，但 metadata 中缺少 order_id: {}", payload);
                    return;
                }

                Order order = orderMapper.findById(localOrderId);
                if (order != null) {
                    processSuccessfulPayment(order, creemOrderId);
                } else {
                    logger.warn("Webhook 对应的订单未找到: {}", localOrderId);
                }
            }
        } catch (Exception e) {
            logger.error("处理 Webhook 时发生错误", e);
            throw new RuntimeException("Error processing webhook: " + e.getMessage());
        }
    }

    @Scheduled(fixedDelay = 60000) // 每5分钟执行一次
    public void checkPendingOrders() {
        logger.info("开始检查 Pending 订单...");
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        List<Order> pendingOrders = orderMapper.findPendingOrdersBefore("PENDING", fiveMinutesAgo);

        for (Order order : pendingOrders) {
            try {
                String creemCheckoutId = order.getCreemCheckoutId();
                if (creemCheckoutId == null || creemCheckoutId.startsWith("TEMP_")) {
                    // 如果超过1小时还是 TEMP，可能创建失败，标记为 FAILED
                    if (order.getCreatedAt().isBefore(LocalDateTime.now().minusHours(1))) {
                        orderMapper.updateStatus(order.getId(), "FAILED", null);
                        logger.info("订单 {} 创建失败或超时，标记为 FAILED", order.getId());
                    }
                    continue;
                }

                // Call Creem API to check status
                String url = creemApiUrl + "/checkouts?checkout_id=" + creemCheckoutId;
                HttpHeaders headers = new HttpHeaders();
                headers.set("x-api-key", creemApiKey);
                HttpEntity<String> entity = new HttpEntity<>(headers);
                logger.info("获取订单状态：{}",url);
                ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
                Map<String, Object> body = response.getBody();
                logger.info("查询订单返回：{}",body);
                if (body != null) {
                    String status = (String) body.get("status");
                    if ("completed".equals(status)) {
                        String creemOrderId = (String) body.get("order_id");
                        // 如果顶层没有 order_id，尝试从 nested order 对象获取
                        if (creemOrderId == null && body.containsKey("order")) {
                            Map<String, Object> orderObj = (Map<String, Object>) body.get("order");
                            creemOrderId = (String) orderObj.get("id");
                        }
                        
                        logger.info("定时任务检测到订单 {} 已支付，正在同步状态...", order.getId());
                        processSuccessfulPayment(order, creemOrderId);
                    } else if ("expired".equals(status)) {
                         orderMapper.updateStatus(order.getId(), "EXPIRED", null);
                         logger.info("订单 {} 已过期，更新状态为 EXPIRED", order.getId());
                    }
                }
            } catch (Exception e) {
                logger.error("检查订单 {} 状态时出错: {}", order.getId(), e.getMessage(),e);
            }
        }
    }

    @Transactional
    public void processSuccessfulPayment(Order order, String creemOrderId) {
        if ("PAID".equals(order.getStatus())) {
            logger.info("订单 {} 已支付，跳过处理", order.getId());
            return;
        }

        logger.info("处理支付成功订单: {}", order.getId());
        
        // Update Order Status with Optimistic Locking
        int updatedRows = orderMapper.updateStatusIfPending(order.getId(), "PAID", creemOrderId);
        if (updatedRows == 0) {
            logger.warn("订单 {} 状态更新失败，可能已被其他线程处理，跳过", order.getId());
            return;
        }
        
        // Add Credits
        Product product = productMapper.findById(order.getProductId());
        User user = userMapper.findById(order.getUserId());
        
        if (product != null && user != null) {
            int oldCredits = user.getCredits();
            int newCredits = oldCredits + product.getCredits();
            user.setCredits(newCredits);
            userMapper.updateCredits(user.getId(), newCredits);
            
            // Log Credit Change
            CreditLog log = new CreditLog(user.getId(), product.getCredits(), newCredits, "Purchase: " + product.getName());
            creditLogMapper.insert(log);
            
            logger.info("用户 {} 积分已更新: {} -> {}", user.getId(), oldCredits, newCredits);

            // 升级为VIP (如果当前是普通用户)
            if (user.getUserLevel() != null && user.getUserLevel() == 0) {
                user.setUserLevel(1);
                userMapper.updateUserLevel(user.getId(), 1);
                logger.info("用户 {} 已升级为 VIP (Level 1)", user.getId());
            }
        }
    }

    private boolean verifySignature(String payload, String signature) {
        try {
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(creemWebhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256_HMAC.init(secret_key);
            byte[] bytes = sha256_HMAC.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hash = new StringBuilder();
            for (byte b : bytes) {
                String hex = Integer.toHexString(0xFF & b);
                if (hex.length() == 1) {
                    hash.append('0');
                }
                hash.append(hex);
            }
            // Use MessageDigest.isEqual for time-constant comparison
            return MessageDigest.isEqual(hash.toString().getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            logger.error("验证签名时发生错误", e);
            return false;
        }
    }
}
