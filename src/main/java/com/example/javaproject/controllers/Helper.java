package com.example.javaproject.controllers;

import org.springframework.stereotype.Controller;

@Controller
public class Helper {
    public String hello() {
        return "Hello World from helper";
    }
}
