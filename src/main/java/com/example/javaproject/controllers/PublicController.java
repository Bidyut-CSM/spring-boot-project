package com.example.javaproject.controllers;


import com.example.javaproject.entity.User;
import com.example.javaproject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
        return ResponseEntity.status(200).body(response);
    }

    @PostMapping("create-user")
    public ResponseEntity<HashMap<String, Object>> createUser(@RequestBody JsonNode body){
        HashMap<String, Object> response = new HashMap();
        int status = 0;
        try {
            String name = body.path("name").asText().trim();
            String username = body.path("username").asText().trim();
            String password = body.path("password").asText();
            if (!body.has("name")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "name not found");
                return ResponseEntity.status(200).body(response);
            } else if(name.equals(null) || name.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "name required");
                return ResponseEntity.status(200).body(response);
            }

            if (!body.has("username")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "username not found");
                return ResponseEntity.status(200).body(response);
            } else if(username.equals(null) || username.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "username required");
                return ResponseEntity.status(200).body(response);
            }

            if (!body.has("password")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "password not found");
                return ResponseEntity.status(200).body(response);
            } else if(password.equals(null) || password.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "password required");
                return ResponseEntity.status(200).body(response);
            }

            HashMap<String, Object> old = userservice.findByUserName(username);
            long total = ((Number) old.get("total")).longValue();
            if (total > 0) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "username already exist!");
                return ResponseEntity.status(200).body(response);
            }

            LocalDateTime current_date = LocalDateTime.now();
            User jEntry = new User();
            jEntry.setName(name);
            jEntry.setUsername(username);
            jEntry.setPassword(password);
            jEntry.setDate(current_date);
            jEntry.setUpdated_date(null);
            Boolean result = userservice.saveEntry(jEntry);
            status = 1;
            response.put("result", jEntry);
            response.put("status", status);
            response.put("message", "success");
            return ResponseEntity.status(201).body(response);
        } catch (Exception e){
            response.put("result", null);
            response.put("status", status);
            response.put("message", "failed! "+e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
