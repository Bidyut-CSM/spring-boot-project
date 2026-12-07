package com.example.javaproject.controllers;

import com.example.javaproject.entity.JournalEntryV2;
import com.example.javaproject.service.JournalEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/jouranl-v2")
public class JournalEntryControllerV2 {
    @Autowired
    private JournalEntryService journalEntryService;

    @GetMapping("list")
    public List<JournalEntryV2> getAll(){
        return null;
    }

    @PostMapping("create")
    public ResponseEntity<HashMap<String, Object>> createEntry(@RequestBody JournalEntryV2 jEntry){
        int status=0;
        Boolean result =  journalEntryService.saveEntry(jEntry);
        status=1;
        HashMap<String, Object> response = new HashMap();
        response.put("result",result);
        response.put("status",status);
        return ResponseEntity.status(200).body(response);
    }

    @GetMapping("get-journal/{id}/{title}")
    public JournalEntryV2 getJournalByid(
            @PathVariable long id,
            @PathVariable String title,
            @RequestParam String content
    ){
        System.out.println("ID: " + id);
        System.out.println("Title: " + title);
        System.out.println("Content: " + content);
        return null;
    }
    @PostMapping("get-journal/{id}/{title}")
    public JournalEntryV2 getJournalByidd(
            @PathVariable long id,
            @PathVariable String title,
            @RequestParam String content,
            @RequestBody JournalEntryV2 jEntry
    ){
        System.out.println("ID: " + id);
        System.out.println("Title: " + title);
        System.out.println("Query Content: " + content);
        System.out.println("Content: " + jEntry.getContent());
        return null;
    }

    @DeleteMapping("delete-journal/{id}")
    public JournalEntryV2 deleteJournalByid(
            @PathVariable long id
    ){
        System.out.println("Journal ID: " + id + " deleted.");
        return null;
    }

    @PutMapping("update/{id}")
    public Boolean updateEntry(@PathVariable long id, @RequestBody JournalEntryV2 jEntry){

        return true;
    }
}
