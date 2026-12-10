package com.example.javaproject.repository;

import com.example.javaproject.allinterface.JournalEntryRepositoryCustom;
import com.example.javaproject.entity.JournalEntryV2;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class JournalEntryRepositoryImpl implements JournalEntryRepositoryCustom {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public Page<JournalEntryV2> searchDynamic(
            Pageable pageable,
            String search,
            ObjectId userid
    ) {

        List<Criteria> conditions = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            Criteria searchCriteria = new Criteria().orOperator(
                    Criteria.where("title").regex(search.trim(), "i"),
                    Criteria.where("content").regex(search.trim(), "i")
            );
            conditions.add(searchCriteria);
        }

        if (userid != null) {
            conditions.add(Criteria.where("userId").is(userid));
        }
        Criteria criteria = new Criteria();

        if (!conditions.isEmpty()) {
            criteria.andOperator(conditions.toArray(new Criteria[0]));
        }

        Query query = new Query(criteria);
        query.with(pageable);
        List<JournalEntryV2> result = mongoTemplate.find(query, JournalEntryV2.class);

        // Count total matching records
        long total = mongoTemplate.count(
                new Query(criteria),
                JournalEntryV2.class
        );

        return new PageImpl<>(result, pageable, total);
    }
}
