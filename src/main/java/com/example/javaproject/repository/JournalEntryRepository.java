package com.example.javaproject.repository;

import com.example.javaproject.entity.JournalEntryV2;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface JournalEntryRepository extends MongoRepository<JournalEntryV2, String> {
}
