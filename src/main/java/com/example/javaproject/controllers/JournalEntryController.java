package com.example.javaproject.controllers;

import com.example.javaproject.entity.JournalEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/jouranl")
public class JournalEntryController {
    @Autowired
    private Helper helper;

    private Map<Long, JournalEntry> JournalEntrys= new HashMap<>();

    @GetMapping("list")
    public List<JournalEntry> getAll(){
        return new ArrayList<JournalEntry>(JournalEntrys.values());
    }

    @PostMapping("create")
    public Boolean createEntry(@RequestBody JournalEntry jEntry){
//        System.out.println("ID: " + jEntry.getId());
//        System.out.println("Title: " + jEntry.getTitle());
//        System.out.println("Title: " + jEntry.getContent());
        JournalEntrys.put(jEntry.getId(), jEntry);
        return true;
    }

    @GetMapping("get-journal/{id}/{title}")
    public JournalEntry getJournalByid(
            @PathVariable long id,
            @PathVariable String title,
            @RequestParam String content
    ){
        System.out.println("ID: " + id);
        System.out.println("Title: " + title);
        System.out.println("Content: " + content);
        return JournalEntrys.get(id);
    }
    @PostMapping("get-journal/{id}/{title}")
    public JournalEntry getJournalByidd(
            @PathVariable long id,
            @PathVariable String title,
            @RequestParam String content,
            @RequestBody JournalEntry jEntry
    ){
        System.out.println("ID: " + id);
        System.out.println("Title: " + title);
        System.out.println("Query Content: " + content);
        System.out.println("Content: " + jEntry.getContent());
        return JournalEntrys.get(id);
    }

    @DeleteMapping("delete-journal/{id}")
    public JournalEntry deleteJournalByid(
            @PathVariable long id
    ){
        System.out.println("Journal ID: " + id + " deleted.");
        return JournalEntrys.remove(id);
    }

    @PutMapping("update/{id}")
    public Boolean updateEntry(@PathVariable long id, @RequestBody JournalEntry jEntry){
        JournalEntrys.put(id, jEntry);
        return true;
    }
}
