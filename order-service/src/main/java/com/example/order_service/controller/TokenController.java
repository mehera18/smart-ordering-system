package com.example.order_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/token")
public class TokenController {

    @GetMapping("/generate")
    public ResponseEntity<Map<String, String>> generateToken() {
        return ResponseEntity.status(HttpStatus.GONE)
                .body(Map.of("error", "Tokens are issued by POST /api/users/login"));
    }
}
