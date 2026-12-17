package com.example.javaproject.service;

import com.example.javaproject.entity.User;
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
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        HashMap<String, Object> user = userservice.findByUserName(username);
        long total = ((Number) user.get("total")).longValue();
        if (total > 0) {
            User useris = ((User) user.get("result"));
            return org.springframework.security.core.userdetails.User.builder()
                    .username(useris.getUsername())
                    .password(useris.getPassword())
                    .roles(useris.getRoles().toArray(new String[0]))
                    .build();
        }
        throw new UsernameNotFoundException("User not found with username: " + username);
    }
}
