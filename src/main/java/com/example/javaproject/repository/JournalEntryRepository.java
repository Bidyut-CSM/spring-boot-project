package com.example.javaproject.repository;

import com.example.javaproject.entity.JournalEntryV2;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import org.springframework.data.domain.Pageable;

public interface JournalEntryRepository extends MongoRepository<JournalEntryV2, ObjectId> {

    long countById(ObjectId id);

    @Query("{ '$or': [ " +
            "{ 'title': { '$regex': ?0, '$options': 'i' } }, " +
            "{ 'content': { '$regex': ?0, '$options': 'i' } } " +
            "] }")
    List<JournalEntryV2> searchByTitleOrContent(String search);
}
