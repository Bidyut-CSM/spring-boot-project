package com.example.javaproject.controllers;

import com.example.javaproject.entity.JournalEntryV2;
import com.example.javaproject.repository.JournalEntryRepository;
import com.example.javaproject.service.JournalEntryService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/jouranl-v2")
public class JournalEntryControllerV2 {
    @Autowired
    private JournalEntryService journalEntryService;


    @GetMapping("list")
    public List<HashMap<String, Object>> getAll(@RequestParam String search){
       return journalEntryService.getAll(search).stream()
               .map(item -> {
                   HashMap<String, Object> data = new HashMap<>();
                   DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a");
                   data.put("id", item.getId());
                   data.put("title", item.getTitle());
                   data.put("content", item.getContent());
                   data.put("date", item.getDate().format(formatter));
                   data.put("updated_date", item.getUpdated_date() == null ? "" : item.getUpdated_date().format(formatter));
                   return data;
               })
               .collect(Collectors.toList());
    }

    @PostMapping("create")
    public ResponseEntity<HashMap<String, Object>> createEntry(@RequestBody JsonNode body){
        HashMap<String, Object> response = new HashMap();
        int status = 0;
        try {
            String title = body.path("title").asText().trim();
            String content = body.path("content").asText().trim();
            if (!body.has("title")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "title not found");
                return ResponseEntity.status(200).body(response);
            } else if(title.equals(null) || title.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "title required");
                return ResponseEntity.status(200).body(response);
            }

            if (!body.has("content")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "content not found");
                return ResponseEntity.status(200).body(response);
            } else if(content.equals(null) || content.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "content required");
                return ResponseEntity.status(200).body(response);
            }

            LocalDateTime current_date = LocalDateTime.now();
            JournalEntryV2 jEntry = new JournalEntryV2();
            jEntry.setTitle(title);
            jEntry.setContent(content);
            jEntry.setDate(current_date);
            Boolean result = journalEntryService.saveEntry(jEntry);
            status = 1;
            response.put("result", jEntry);
            response.put("status", status);
            response.put("message", "success");
            return ResponseEntity.status(200).body(response);
        } catch (Exception e){
            response.put("result", null);
            response.put("status", status);
            response.put("message", "failed! "+e.getMessage());
            return ResponseEntity.status(500).body(response);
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
            @RequestParam String id_
    ){
        HashMap<String, Object> result = journalEntryService.findById(id);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result.get("result"));
        response.put("total",result.get("total"));
        response.put("status",1);
        return ResponseEntity.status(200).body(response);
    }

    @DeleteMapping("delete-journal/{id}")
    public ResponseEntity<HashMap<String, Object>> deleteJournalByid(
            @PathVariable ObjectId id,
            @RequestParam String id_
    ){
        Boolean result =  journalEntryService.deleteById(id);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result);
        response.put("status",1);
        return ResponseEntity.status(200).body(response);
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
                return ResponseEntity.status(200).body(response);
            }

            String title = body.path("title").asText().trim();
            String content = body.path("content").asText().trim();
            if (!body.has("title")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "title not found");
                return ResponseEntity.status(200).body(response);
            } else if(title.equals(null) || title.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "title required");
                return ResponseEntity.status(200).body(response);
            }

            if (!body.has("content")) {
                response.put("result", null);
                response.put("status", status);
                response.put("message", "content not found");
                return ResponseEntity.status(200).body(response);
            } else if(content.equals(null) || content.isEmpty()){
                response.put("result", null);
                response.put("status", status);
                response.put("message", "content required");
                return ResponseEntity.status(200).body(response);
            }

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
            return ResponseEntity.status(200).body(response);
        } catch (Exception e){
            response.put("result", null);
            response.put("status", status);
            response.put("message", "failed! "+e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
