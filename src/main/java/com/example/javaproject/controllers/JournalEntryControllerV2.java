package com.example.javaproject.controllers;

import com.example.javaproject.entity.JournalEntryV2;
import com.example.javaproject.entity.User;
import com.example.javaproject.repository.JournalEntryRepository;
import com.example.javaproject.service.JournalEntryService;
import com.example.javaproject.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/jouranl-v2")
public class JournalEntryControllerV2 {
    @Autowired
    private JournalEntryService journalEntryService;

    @Autowired
    private UserService userservice;


    @GetMapping("list")
    public ResponseEntity<HashMap<String, Object>> getAll(
            @RequestParam(required = false,defaultValue = "1") int page,
            @RequestParam(required = false,defaultValue = "10") int limit,
            @RequestBody JsonNode body
    ){
        String search = body.path("search").asText().trim();
        String sortDirection = body.path("sortDirection").asText().trim();
        String useridString = body.path("userid").asText().trim();
        ObjectId userid = new ObjectId(useridString);

        String search_ = (search==null || search.equals("")) ? "" : search.toLowerCase(Locale.ROOT).trim();
        int page_ = (page <=0 ) ? 1 : page;
        int limit_ = (limit <=0 ) ? 10 : limit;

        Sort.Direction direction = sortDirection.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page_ - 1, limit_, Sort.by(direction, "id"));
        Page<JournalEntryV2> result=journalEntryService.searchDynamicData(pageable,search_,userid);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a");
        List<HashMap<String, Object>> list = result.getContent()
               .stream()
               .map(item -> {
                   HashMap<String, Object> data = new HashMap<>();
                   data.put("id", item.getId().toHexString());
                   data.put("userId", item.getUserId().toHexString());
                   data.put("title", item.getTitle());
                   data.put("content", item.getContent());
                   data.put("date", item.getDate().format(formatter));
                   data.put("updated_date", item.getUpdated_date() == null ? "" : item.getUpdated_date().format(formatter));
                   return data;
               })
               .collect(Collectors.toList());

        HashMap<String, Object> response = new HashMap<>();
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
    }

    @PostMapping("create")
    public ResponseEntity<HashMap<String, Object>> createEntry(@RequestBody JsonNode body){
        HashMap<String, Object> response = new HashMap();
        int status = 0;
        try {
            String title = body.path("title").asText().trim();
            String content = body.path("content").asText().trim();
            String userIdStr = body.path("userid").asText();
            if (!body.has("userid")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "user id not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            } else if(userIdStr.equals(null) || userIdStr.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "user id required");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            ObjectId userId = new ObjectId(userIdStr);

            if (!body.has("title")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "title not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            } else if(title.equals(null) || title.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "title required");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            if (!body.has("content")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "content not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            } else if(content.equals(null) || content.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "content required");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            HashMap<String, Object> user = userservice.findById(userId);
            long usertotal = ((Number) user.get("total")).longValue();
            if(usertotal <=0 ){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "user not found!");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }
            User userIs = (User) user.get("result");

            LocalDateTime current_date = LocalDateTime.now();
            JournalEntryV2 jEntry = new JournalEntryV2();
            jEntry.setUserId(userId);
            jEntry.setTitle(title);
            jEntry.setContent(content);
            jEntry.setDate(current_date);
            //jEntry.setUpdated_date(current_date);
            Boolean result = journalEntryService.saveEntry(jEntry,userId);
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

    @PostMapping("create-many-123")
    public ResponseEntity<HashMap<String, Object>> createAllEntry(@RequestBody JsonNode body){
        HashMap<String, Object> response = new HashMap();
        int status = 0;
        try {
            JsonNode data_list;
            if (!body.has("data_list")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "data_list not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }
            data_list = body.path("data_list");
            List<JournalEntryV2> save_list = new ArrayList<>();
            for (JsonNode item : data_list) {
               if(!item.has("title")){
                   response.put("result", null);
                   response.put("status", status);
                   response.put("message", "title not found in data_list");
                   return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
               }
                if(!item.has("content")){
                    response.put("result", null);
                    response.put("status", status);
                    response.put("message", "content not found in data_list");
                    return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
                }
                JournalEntryV2 jEntry = new JournalEntryV2();
                jEntry.setTitle(item.path("title").asText().trim());
                jEntry.setContent(item.path("content").asText().trim());
                jEntry.setDate(LocalDateTime.now());
                save_list.add(jEntry);
            }

            List<JournalEntryV2> result = journalEntryService.saveAllEntry(save_list);
            status = 1;
            response.put("result", result);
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
//    public ResponseEntity<HashMap<String, Object>> createEntry(@RequestBody JournalEntryV2 jEntry){
//        int status=0;
//        jEntry.setDate(LocalDateTime.now());
//        Boolean result =  journalEntryService.saveEntry(jEntry);
//        status=1;
//        HashMap<String, Object> response = new HashMap();
//        response.put("result",jEntry);
//        response.put("status",status);
//        return ResponseEntity.status(200).body(response);
//    }

    @GetMapping("get-journal-byid/{id}")
    public ResponseEntity<HashMap<String, Object>> getJournalByid(
            @PathVariable ObjectId id,
            @RequestParam(required = false) String id_
    ){
        HashMap<String, Object> result = journalEntryService.findById(id);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result.get("result"));
        response.put("total",result.get("total"));
        response.put("status",1);
        return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
    }

    @DeleteMapping("delete-journal/{id}/{userid}")
    public ResponseEntity<HashMap<String, Object>> deleteJournalByid(
            @PathVariable ObjectId id,
            @PathVariable ObjectId userid,
            @RequestParam String id_
    ){
        Boolean result =  journalEntryService.deleteById(id,userid);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result);
        response.put("status",1);
        return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
    }

    @PutMapping("update/{id}")
    public ResponseEntity<HashMap<String, Object>> updateEntry(
            @PathVariable ObjectId id,
            @RequestBody JsonNode body
    ){
        HashMap<String, Object> response = new HashMap();
        int status = 0;
        try {
            HashMap<String, Object> old = journalEntryService.findById(id);
            long total = ((Number) old.get("total")).longValue();
            if (total <= 0) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "Journal entry not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            String title = body.path("title").asText().trim();
            String content = body.path("content").asText().trim();
            String userIdStr = body.path("userid").asText();
            if (!body.has("userid")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "user id not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            } else if(userIdStr.equals(null) || userIdStr.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "user id required");
                return ResponseEntity.status(200).body(response);
            }
            ObjectId userId = new ObjectId(userIdStr);
            if (!body.has("title")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "title not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            } else if(title.equals(null) || title.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "title required");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            if (!body.has("content")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "content not found");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            } else if(content.equals(null) || content.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "content required");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }

            HashMap<String, Object> user = userservice.findById(userId);
            long usertotal = ((Number) user.get("total")).longValue();
            if(usertotal <=0 ){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "user not found!");
                return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
            }
            User userIs = (User) user.get("result");
            LocalDateTime current_date = LocalDateTime.now();

            JournalEntryV2 jEntry = (JournalEntryV2) old.get("result");
            jEntry.setTitle(title);
            jEntry.setContent(content);
            jEntry.setUpdated_date(current_date);
            Boolean result = journalEntryService.saveEntry(jEntry);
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
