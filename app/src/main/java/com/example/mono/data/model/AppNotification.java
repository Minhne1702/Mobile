package com.example.mono.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "notifications")
public class AppNotification {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String title;
    private String message;
    private Date sentAt;

    public AppNotification() {}

    @Ignore
    public AppNotification(String title, String message, Date sentAt) {
        this.title = title;
        this.message = message;
        this.sentAt = sentAt;
    }

    // Getters and Setters...
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Date getSentAt() { return sentAt; }
    public void setSentAt(Date sentAt) { this.sentAt = sentAt; }
}

