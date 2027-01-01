package com.example.javaproject.controllers;

import com.example.javaproject.entity.JournalEntryV1;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/jouranl-v1")
public class JournalEntryController {
    @Autowired
    private Helper helper;

    private Map<Long, JournalEntryV1> journalEntryV1= new HashMap<>();

    @GetMapping("list")
    public List<JournalEntryV1> getAll(){
        return new ArrayList<JournalEntryV1>(journalEntryV1.values());
    }

    @PostMapping("create")
    public Boolean createEntry(@RequestBody JournalEntryV1 jEntry){
//        System.out.println("ID: " + jEntry.getId());
//        System.out.println("Title: " + jEntry.getTitle());
//        System.out.println("Title: " + jEntry.getContent());
        //journalEntryV1.put(jEntry.getId(), jEntry);
        return true;
    }

    @GetMapping("get-journal/{id}/{title}")
    public JournalEntryV1 getJournalByid(
            @PathVariable long id,
            @PathVariable String title,
            @RequestParam String content
    ){
        System.out.println("ID: " + id);
        System.out.println("Title: " + title);
        System.out.println("Content: " + content);
        return journalEntryV1.get(id);
    }
    @PostMapping("get-journal/{id}/{title}")
    public JournalEntryV1 getJournalByidd(
            @PathVariable long id,
            @PathVariable String title,
            @RequestParam String content,
            @RequestBody JournalEntryV1 jEntry
    ){
        System.out.println("ID: " + id);
        System.out.println("Title: " + title);
        System.out.println("Query Content: " + content);
        //System.out.println("Content: " + jEntry.getContent());
        return journalEntryV1.get(id);
    }

    @DeleteMapping("delete-journal/{id}")
    public JournalEntryV1 deleteJournalByid(
            @PathVariable long id
    ){
        System.out.println("Journal ID: " + id + " deleted.");
        return journalEntryV1.remove(id);
    }

    @PutMapping("update/{id}")
    public Boolean updateEntry(@PathVariable long id, @RequestBody JournalEntryV1 jEntry){
        journalEntryV1.put(id, jEntry);
        return true;
    }
}
