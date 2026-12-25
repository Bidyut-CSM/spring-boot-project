package com.example.javaproject.controllers;


import com.example.javaproject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class Helper {

    @Autowired
    private UserService userservice;

    public String hello() {
        return "Hello World from helper";
    }

}
