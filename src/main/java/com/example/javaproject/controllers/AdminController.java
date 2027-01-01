package com.example.javaproject.controllers;


import com.example.javaproject.entity.User;
import com.example.javaproject.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userservice;

    @GetMapping("user-list")
    public ResponseEntity<HashMap<String, Object>> getAllUserList(
            @RequestParam(required = false,defaultValue = "1") int page,
            @RequestParam(required = false,defaultValue = "10") int limit,
            @RequestBody JsonNode body
    ){
        HashMap<String, Object> response = new HashMap<>();
        try {
            String search = body.path("search").asText().trim();
            String sortDirection = body.path("sortDirection").asText().trim();
            String search_ = (search==null || search.equals("")) ? "" : search.toLowerCase(Locale.ROOT).trim();
            int page_ = (page <=0 ) ? 1 : page;
            int limit_ = (limit <=0 ) ? 10 : limit;

            Sort.Direction direction = sortDirection.equalsIgnoreCase("asc")
                    ? Sort.Direction.ASC
                    : Sort.Direction.DESC;

            Pageable pageable = PageRequest.of(page_ - 1, limit_, Sort.by(direction, "id"));
            //List<JournalEntryV2> list;
            Page<User> result;
        if(search_.equals("")){
            result = userservice.getAll(pageable,"");
        } else {
            result = userservice.searchByName(pageable,search_);
        }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a");
            List<HashMap<String, Object>> list = result.getContent()
                    .stream()
                    .map(item -> {
                        HashMap<String, Object> data = new HashMap<>();
                        data.put("id", item.getId().toHexString());
                        data.put("name", item.getName());
                        data.put("username", item.getUsername());
                        data.put("password", item.getPassword());
                        //data.put("journal_entries", item.getJournalEntries());
                        data.put("date", item.getDate().format(formatter));
                        data.put("updated_date", item.getUpdated_date() == null ? "" : item.getUpdated_date().format(formatter));
                        return data;
                    })
                    .collect(Collectors.toList());


            response.put("data", list);
            response.put("current_page", result.getNumber() + 1);
            response.put("per_page", result.getSize());
            response.put("total_records", result.getTotalElements());
            response.put("total_pages", result.getTotalPages());
            response.put("first_page", result.isFirst());
            response.put("last_page", result.isLast());
            response.put("status", 1);
            response.put("message", "success");
            return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
        } catch (Exception e) {
            System.out.printf("Exception: %s%n", e.getMessage());
            response.put("status", 0);
            response.put("message", "failed");
            return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
        }
    }

    @PostMapping("create")
    public ResponseEntity<HashMap<String, Object>> createAdmin(@RequestBody JsonNode body){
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
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            } else if(name.equals(null) || name.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "name required");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            if (!body.has("username")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "username not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            } else if(username.equals(null) || username.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "username required");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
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
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            HashMap<String, Object> old = userservice.findByUserName(username);
            long total = ((Number) old.get("total")).longValue();
            if (total > 0) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "username already exist!");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            LocalDateTime current_date = LocalDateTime.now();
            User jEntry = new User();
            jEntry.setName(name);
            jEntry.setUsername(username);
            jEntry.setPassword(passwordEncoder.encode(password));
            jEntry.setDate(current_date);
            jEntry.setUpdated_date(null);
            jEntry.setRoles(Arrays.asList("ADMIN"));
            Boolean result = userservice.saveEntry(jEntry);
            status = 1;
            response.put("result", jEntry);
            response.put("status", status);
            response.put("message", "success");
            return ResponseEntity.status(201).contentType(MediaType.APPLICATION_JSON).body(response);
        } catch (Exception e){
            response.put("result", null);
            response.put("status", status);
            response.put("message", "failed! "+e.getMessage());
            return ResponseEntity.status(500).contentType(MediaType.APPLICATION_JSON).body(response);
        }
    }


    @GetMapping("get-admin-byid/{id}")
    public ResponseEntity<HashMap<String, Object>> getUserByid(
            @PathVariable ObjectId id,
            @RequestParam(required = false) String id_
    ){
        HashMap<String, Object> result = userservice.findById(id);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result.get("result"));
        response.put("total",result.get("total"));
        response.put("status",1);
        return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
    }

    @DeleteMapping("delete-admin/{id}")
    public ResponseEntity<HashMap<String, Object>> deleteUserByid(
            @PathVariable ObjectId id,
            @RequestParam String id_
    ){
        Boolean result =  userservice.deleteById(id);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result);
        response.put("status",1);
        return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
    }

    @PutMapping("update-admin/{id}")
    public ResponseEntity<HashMap<String, Object>> updateEntry(
            @PathVariable ObjectId id,
            @RequestBody JsonNode body
    ){
        HashMap<String, Object> response = new HashMap();
        int status = 0;
        try {
            //String ObjIdToStringId= id.toHexString();
            HashMap<String, Object> old = userservice.findById(id);
            long total = ((Number) old.get("total")).longValue();
            if (total <= 0) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "User not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            String name = body.path("name").asText().trim();
            String username = body.path("username").asText().trim();
            String password = body.path("password").asText();
            if (!body.has("name")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "name not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            } else if(name.equals(null) || name.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "name required");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            LocalDateTime current_date = LocalDateTime.now();

            User jEntry = (User) old.get("result");
            jEntry.setName(name);
            if(!username.equals("") && !username.equals(null) && !username.isEmpty()){
                HashMap<String, Object> checkuserid = userservice.findByUserNameAndNotEqualId(id,username);
                long total_checkuserid = ((Number) checkuserid.get("total")).longValue();
                if (total_checkuserid > 0) {
                    response.put("result", null);
                    response.put("status", status);
                    response.put("message", "username already exist!");
                    return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
                }
                jEntry.setUsername(username);
            }
            if(!password.equals("") && !password.equals(null) && !password.isEmpty()){
                jEntry.setPassword(passwordEncoder.encode(password));
            }
            jEntry.setUpdated_date(current_date);
            Boolean result = userservice.saveEntry(jEntry);
            status = 1;
            response.put("result", jEntry);
            response.put("status", status);
            response.put("message", "Updated successfully.");
            return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
        } catch (Exception e){
            response.put("result", null);
            response.put("status", status);
            response.put("message", "failed! "+e.getMessage());
            return ResponseEntity.status(500).contentType(MediaType.APPLICATION_JSON).body(response);
        }
    }
}
