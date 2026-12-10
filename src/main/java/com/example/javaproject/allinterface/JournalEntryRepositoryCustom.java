package com.example.javaproject.allinterface;

import com.example.javaproject.entity.JournalEntryV2;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JournalEntryRepositoryCustom {

    Page<JournalEntryV2> searchDynamic(
            Pageable pageable,
            String search,
            ObjectId userid
    );
}
