package com.example.javaproject.controllers;

import com.example.javaproject.entity.User;
import com.example.javaproject.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import java.util.HashMap;


@Controller
@Slf4j
@RequestMapping("/web")
public class WebController {
    //private static final Logger logger = LoggerFactory. getLogger(WebController.class);
    @Autowired
    private UserService userservice;

    @GetMapping("/users-page")
    public String usersPage(
            @RequestParam(required = false) String userid_,
            Model model
    ) {
        try {
            ObjectId userid = null;
            HashMap<String, Object> users_data;
            long total = 0;
            User user=null;
            try {
                 if(userid_ != null && !userid_.trim().isEmpty()){
                     userid = new ObjectId(userid_);
                     users_data = userservice.findById(userid);
                     total = ((Number) users_data.get("total")).longValue();
                     user = (User) users_data.get("result");
                 }
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage());
            }

            model.addAttribute("pageTitle", "User Management");
            model.addAttribute("username", "Rohit");
            model.addAttribute("users", user);
            model.addAttribute("total", total);

            return "users";
        } catch (Exception e){
//            logger.error("Exception: {}",e.getMessage());
            log.error("Exception: {}",e.getMessage());
            model.addAttribute("errorMessage",e.getMessage());
            return "error";
        }
    }
}
