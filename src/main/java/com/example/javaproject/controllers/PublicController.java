package com.example.javaproject.controllers;


import com.example.javaproject.entity.User;
import com.example.javaproject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.util.HashMap;

@RestController
@RequestMapping("/")
public class PublicController {

    @Autowired
    private UserService userservice;

    @Value("${spring.application.name}")
    private String appName;

    @GetMapping
    public ResponseEntity<HashMap<String, Object>> HealthCheck() {
       HashMap<String,Object> response = new HashMap<>();
        String message = "Ok. from "+appName;
        response.put("status", 1);
        response.put("message", message);
        return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
    }

}
