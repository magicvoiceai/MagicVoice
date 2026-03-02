package com.smart.serve.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Welcome to Smart Serve Backend!";
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Backend is running";
    }
}