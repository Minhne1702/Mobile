package com.example.mono.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.mono.data.model.Feedback;

import java.util.List;

@Dao
public interface FeedbackDao {

    @Insert
    void insertFeedback(Feedback feedback);

    @Query("SELECT * FROM feedbacks ORDER BY createdAt DESC")
    List<Feedback> getAllFeedbacks();

    @Query("UPDATE feedbacks SET status = :status WHERE id = :feedbackId")
    void updateStatus(long feedbackId, String status);
}

