package com.example.javaproject.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Document(collection = "users")
public class User {

    @Id
    private ObjectId id;

    @NotNull(message = "Name is required")
    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "userid is required")
    @NotBlank(message = "userid is required")
    @Indexed(unique = true)
    private String username;

    @NotNull(message = "password is required")
    @NotBlank(message = "password is required")
    private String password;

    @DBRef
    private List<JournalEntryV2> journalEntries = new ArrayList<>();

    @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss a")
    private LocalDateTime date = LocalDateTime.now();

    @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss a")
    private LocalDateTime updated_date = null;

    private List<String> roles;

}
