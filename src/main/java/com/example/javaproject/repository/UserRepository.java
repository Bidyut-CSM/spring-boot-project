package com.example.javaproject.repository;

import com.example.javaproject.entity.User;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, ObjectId> {

    long countById(ObjectId id);

    @Query("{ 'and': [ " +
            "{ 'name': { '$regex': ?0, '$options': 'i' } }, " +
            "] }")
    Page<User> searchByName(
            Pageable pageable,
            String search
    );

    @Query("{ 'and': [ " +
            "{ 'username': ?0 }, " +
            "] }")
    Optional<User> findByUserName(
            String username
    );

    @Query(value = "{ '$and': [ " +
            "{ 'username': ?0 } " +
            "] }", count = true)
    long countByUserName(String username);

    @Query(value = "{ '$and': ["+
            "{ 'username': ?0 },"+
            "{ '_id': { '$ne': ?1 } }"+
            "] }")
    Optional<User> findByUserNameAndNotEqualId(
            String username, ObjectId id
    );
    @Query(value = "{ '$and': ["+
            "{ 'username': ?0 },"+
            "{ '_id': { '$ne': ?1 } }"+
            "] }", count = true)
    long cuntByUserNameAndNotEqualId(
            String username, ObjectId id
    );
}
