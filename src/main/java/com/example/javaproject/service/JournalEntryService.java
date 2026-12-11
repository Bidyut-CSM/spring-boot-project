package com.example.javaproject.service;

import com.example.javaproject.entity.JournalEntryV2;
import com.example.javaproject.entity.User;
import com.example.javaproject.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Service
public class JournalEntryService {

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private UserService userservice;

    //@Transactional
    public Boolean saveEntry(JournalEntryV2 journalEntryV2,ObjectId userId) throws Exception {
       try {
           HashMap<String, Object> user = userservice.findById(userId);
           long total = ((Number) user.get("total")).longValue();
           if (total <= 0) {
               return false;
           }
           User userIs = (User) user.get("result");
           JournalEntryV2 saved = journalEntryRepository.save(journalEntryV2);
           userIs.getJournalEntries().add(saved);
           userservice.saveEntry(userIs);
           return true;
       } catch (Exception e) {
           System.out.println(e.getMessage());
           throw new Exception(e.getMessage());
//           throw new RuntimeException(e.getMessage());
       }
    }
    
    public Boolean saveEntry(JournalEntryV2 journalEntryV2) {
        JournalEntryV2 saved = journalEntryRepository.save(journalEntryV2);
        return true;
    }

    public List<JournalEntryV2> saveAllEntry(List<JournalEntryV2> journalEntries) {
        return journalEntryRepository.saveAll(journalEntries);
    }

    public Page<JournalEntryV2> getAll(
            Pageable pageable,
            String search
    ) {
        return journalEntryRepository.findAll(pageable);
    }

    public Page<JournalEntryV2> searchByTitleOrContent(
            Pageable pageable,
            String search
    ) {
        return journalEntryRepository.searchByTitleOrContent(pageable,search);
    }
    public Page<JournalEntryV2> searchDynamicData(
            Pageable pageable,
            String search,
            ObjectId userid
    ) {
        return journalEntryRepository.searchDynamic(
                pageable,
                search,
                userid
        );
    }

    public HashMap<String, Object> findById(ObjectId id) {
        Optional<JournalEntryV2> result = journalEntryRepository.findById(id);
        long total = journalEntryRepository.countById(id);
        HashMap<String, Object> response = new HashMap();
        response.put("result",result.orElse(null));
        response.put("total",total);
        return response;
    }

    public Boolean deleteById(ObjectId id,ObjectId userId) {
        HashMap<String, Object> user = userservice.findById(userId);
        long total = ((Number) user.get("total")).longValue();
        if (total <= 0) {
            return false;
        }
        User userIs = (User) user.get("result");
        journalEntryRepository.deleteById(id);
        userIs.getJournalEntries().removeIf(item -> item.getId().equals(id));
        userservice.saveEntry(userIs);
        return true;
    }
}
