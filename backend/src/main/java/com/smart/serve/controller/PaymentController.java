package com.smart.serve.controller;

import com.smart.serve.dto.PaymentCheckoutRequest;
import com.smart.serve.service.PaymentService;
import com.smart.serve.util.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentController.class);
    @Autowired
    private PaymentService paymentService;

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> createCheckout(@RequestBody PaymentCheckoutRequest request) {
        Long userId = UserContext.getCurrentUserId();
        LOGGER.info("User {} is creating a checkout for product {}", userId, request.getProductId());
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            Map<String, Object> result = paymentService.createCheckout(userId, request.getProductId(), request.getSuccessUrl());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestHeader("creem-signature") String signature, @RequestBody String payload) {
        try {
            paymentService.handleWebhook(signature, payload);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
