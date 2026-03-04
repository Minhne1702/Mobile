package com.example.mono.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.example.mono.data.local.db.DateConverter;

import java.util.Date;

@Entity(tableName = "feedbacks")
@TypeConverters(DateConverter.class)
public class Feedback {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private long userId;
    private String title;
    private String message;
    private String status; // "New", "Read", "Archived"
    private Date createdAt;

    public Feedback() {
    }

    @Ignore
    public Feedback(long userId, String title, String message) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.status = "New";
        this.createdAt = new Date();
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}

