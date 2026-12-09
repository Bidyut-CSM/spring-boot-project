package com.example.javaproject.repository;

import com.example.javaproject.entity.User;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface UserRepository extends MongoRepository<User, ObjectId> {

    long countById(ObjectId id);

    @Query("{ 'and': [ " +
            "{ 'name': { '$regex': ?0, '$options': 'i' } }, " +
            "] }")
    Page<User> searchByName(
            Pageable pageable,
            String search
    );
}
