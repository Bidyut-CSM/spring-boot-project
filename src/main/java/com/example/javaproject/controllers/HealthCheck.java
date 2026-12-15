package com.example.javaproject.controllers;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
@RequestMapping("/")
public class HealthCheck {

    @Value("${spring.application.name}")
    private String appName;

    @GetMapping
    public ResponseEntity<HashMap<String, Object>> HealthCheck() {
       HashMap<String,Object> response = new HashMap<>();
        String message = "Ok. from "+appName;
        response.put("status", 1);
        response.put("message", message);
        return ResponseEntity.status(200).body(response);
    }
}
