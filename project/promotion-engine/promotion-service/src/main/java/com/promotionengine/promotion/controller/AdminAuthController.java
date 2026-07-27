package com.promotionengine.promotion.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.password:admin123}")
    private String adminPassword;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login() {
        // Login removed: always allow access to admin without credentials
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("token", "admin-session-token");
        resp.put("username", adminUsername);
        return ResponseEntity.ok(resp);
    }
}
