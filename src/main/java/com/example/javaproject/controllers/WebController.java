package com.example.javaproject.controllers;

import com.example.javaproject.entity.User;
import com.example.javaproject.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import java.util.HashMap;


@Controller
@RequestMapping("/web")
public class WebController {

    @Autowired
    private UserService userservice;

    @GetMapping("/users-page")
    public String usersPage(
            @RequestParam(required = false) String userid_,
            Model model
    ) {
        try {
//            ObjectId userid = null;
//            try {
//                 userid = (userid_ == null || userid_.isBlank()) ? null :  new ObjectId(userid_);
//            } catch (Exception e) {
//                throw new RuntimeException(e.getMessage());
//            }
            // Example: Fetch users from MongoDB
            //HashMap<String, Object> users_data = userservice.findById(userid);
            long total = 1;//((Number) users_data.get("total")).longValue();
            System.out.println(total);
            //User user = (User) users_data.get("result");
            System.out.println("total"+total);
            System.out.println("userid"+userid_);
            model.addAttribute("pageTitle", "User Management");
            model.addAttribute("username", "Rohit");
            model.addAttribute("users", "user");
            model.addAttribute("total", total);
            // Returns /WEB-INF/views/users.jsp
            return "users";
        } catch (Exception e){
            System.out.printf("Exception: %s%n", e.getMessage());
            model.addAttribute("errorMessage",e.getMessage());
            return "error";
        }
    }
}
