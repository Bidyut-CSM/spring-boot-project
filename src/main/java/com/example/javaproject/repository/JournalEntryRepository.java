package com.example.javaproject.repository;

import com.example.javaproject.entity.JournalEntryV2;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface JournalEntryRepository extends MongoRepository<JournalEntryV2, ObjectId> {
    long countById(ObjectId id);
}
