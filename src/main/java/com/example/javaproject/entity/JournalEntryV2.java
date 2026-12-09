package com.example.javaproject.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;


@Document(collection = "journal_entries")

@Getter
@Setter
public class JournalEntryV2 {

    @Id
    private ObjectId id;

    @NotNull(message = "userid is required")
    @NotBlank(message = "userid is required")
    private ObjectId userId;

    @NotNull(message = "Title is required")
    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Content is required")
    @NotBlank(message = "Content is required")
    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss a")
    private LocalDateTime date = LocalDateTime.now();

    @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss a")
    private LocalDateTime updated_date = null;

    /*public LocalDateTime getUpdated_date() {
        return updated_date;
    }

    public void setUpdated_date(LocalDateTime updated_date) {
        this.updated_date = updated_date;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
*/
}
