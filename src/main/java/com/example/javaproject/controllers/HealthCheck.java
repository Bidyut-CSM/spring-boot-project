package com.example.javaproject.controllers;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheck {

    @Value("${spring.application.name}")
    private String appName;
    @GetMapping("/")
    public String HealthCheck() {
        return "Ok. from "+appName;
    }
}
