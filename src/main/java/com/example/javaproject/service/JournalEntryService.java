package com.example.javaproject.service;

import com.example.javaproject.entity.JournalEntryV2;
import com.example.javaproject.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Service
public class JournalEntryService {

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    public Boolean saveEntry(JournalEntryV2 journalEntryV2) {
        journalEntryRepository.save(journalEntryV2);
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

    public HashMap<String, Object> findById(ObjectId id) {
        Optional<JournalEntryV2> result = journalEntryRepository.findById(id);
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
