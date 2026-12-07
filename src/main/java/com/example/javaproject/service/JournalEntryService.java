package com.example.javaproject.service;

import com.example.javaproject.entity.JournalEntryV2;
import com.example.javaproject.repository.JournalEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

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
        journalEntryRepository.save(journalEntryV2);
        return true;
    }
}
