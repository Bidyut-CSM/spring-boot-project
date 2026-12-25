package com.example.javaproject.service;

import com.example.javaproject.entity.User;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.HashMap;
import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private UserService userservice;

    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        User userdata = userservice.findByUserNameV2(username);
        long total = userservice.countByUserNameV2(username);
        if (total <= 0) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
        List<String> roles= userdata.getRoles();
        String user_name= userdata.getUsername();
        String password= userdata.getPassword();

        if (roles == null || roles.isEmpty()) {
            throw new UsernameNotFoundException("User has no assigned roles");
        }
//        return org.springframework.security.core.userdetails.User.builder()
//                .username(user_name)
//                .password(password)
//                .roles(roles.toArray(new String[0]))
//                .build();
        return org.springframework.security.core.userdetails.User
                .withUsername(user_name)
                .password(password)
                .roles(roles.toArray(new String[0]))
                .build();

    }
}
