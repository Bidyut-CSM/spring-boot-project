package com.example.javaproject.service;

import com.example.javaproject.entity.JournalEntryV2;
import com.example.javaproject.entity.User;
import com.example.javaproject.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {


//    @Autowired
//    private PasswordEncoder passwordEncoder;

   //private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    private UserRepository userrepository;

    public Boolean saveEntry(User user) {
        userrepository.save(user);
        return true;
    }

    public Page<User> getAll(
            Pageable pageable,
            String search
    ) {
        return userrepository.findAll(pageable);
    }

    public Page<User> searchByName(
            Pageable pageable,
            String search
    ) {
        return userrepository.searchByName(pageable,search);
    }

    public Page<User> searchByUserId(
            Pageable pageable,
            ObjectId id
    ) {
        return userrepository.searchByUserId(pageable,id);
    }



    public HashMap<String, Object> findById(ObjectId id) {
        Optional<User> result = userrepository.findById(id);
        long total = userrepository.countById(id);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result.orElse(null));
        response.put("total",total);
        return response;
    }

    public User findByUserNameV2(String username) {
        return userrepository.findByUserName(username);
    }
    public long countByUserNameV2(String username) {
        return userrepository.countByUserName(username);
    }
    public HashMap<String, Object> findByUserName(String username) {
        User result = userrepository.findByUserName(username);
        long total = userrepository.countByUserName(username);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result);
        response.put("total",total);
        return response;
    }

    public HashMap<String, Object> findByUserNameAndNotEqualId(ObjectId id,String username) {
        Optional<User> result = userrepository.findByUserNameAndNotEqualId(username,id);
        long total = userrepository.cuntByUserNameAndNotEqualId(username,id);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result.orElse(null));
        response.put("total",total);
        return response;
    }

    public Boolean deleteById(ObjectId id) {
        userrepository.deleteById(id);
        return true;
    }

    public User AuthenticateUser() {
        Authentication authenticate_user = SecurityContextHolder.getContext().getAuthentication();
        String username = "";
        if (authenticate_user != null && authenticate_user.isAuthenticated() && !(authenticate_user instanceof AnonymousAuthenticationToken)) {
            username = authenticate_user.getName();
            return this.findByUserNameV2(username);
        }
        return null;
    }
}
