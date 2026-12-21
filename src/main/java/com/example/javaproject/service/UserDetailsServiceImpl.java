package com.example.javaproject.service;

import com.example.javaproject.entity.User;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserService userservice;

    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        HashMap<String, Object> user = userservice.findByUserName(username);
        long total = ((Number) user.get("total")).longValue();
        if (total <= 0) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
        User users = (User) user.get("result");
        if (users.getRoles() == null || users.getRoles().isEmpty()) {
            throw new UsernameNotFoundException("User has no assigned roles");
        }
//        return org.springframework.security.core.userdetails.User.builder()
//                .username(users.getUsername())
//                .password(users.getPassword())
//                .roles(users.getRoles().toArray(new String[0]))
//                .build();
        return org.springframework.security.core.userdetails.User
                .withUsername(users.getUsername())
                .password(users.getPassword())
                .roles(users.getRoles().toArray(new String[0]))
                .build();

    }
}
