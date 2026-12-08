package com.example.javaproject.service;

import com.example.javaproject.entity.JournalEntryV2;
import com.example.javaproject.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Service
//@Component
public class JournalEntryService {

    @Autowired
    private JournalEntryRepository journalEntryRepository;

//    private final JournalEntryRepository journalEntryRepository;
//    public JournalEntryService(
//            JournalEntryRepository journalEntryRepository) {
//        this.journalEntryRepository = journalEntryRepository;
//    }

    public Boolean saveEntry(JournalEntryV2 journalEntryV2) {
//        journalEntryV2.setDate(LocalDateTime.now());
        journalEntryRepository.save(journalEntryV2);
        return true;
    }

    public List<JournalEntryV2> getAll(String search) {
        return journalEntryRepository.findAll();
    }

    public HashMap<String, Object> findById(ObjectId id) {
        Optional<JournalEntryV2> result = journalEntryRepository.findById(id);
//      long total = journalEntryRepository.count();// for count all documents
        long total = journalEntryRepository.countById(id);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result.orElse(null));
        response.put("total",total);
        return response;
    }

    public Boolean deleteById(ObjectId id) {
        journalEntryRepository.deleteById(id);
        return true;
    }
}
