package com.example.mono.data.repository;

import com.example.mono.data.local.dao.FeedbackDao;
import com.example.mono.data.model.Feedback;

import java.util.List;

public class FeedbackRepository {
    private final FeedbackDao feedbackDao;

    public FeedbackRepository(FeedbackDao feedbackDao) {
        this.feedbackDao = feedbackDao;
    }

    public void insertFeedback(Feedback feedback) {
        feedbackDao.insertFeedback(feedback);
    }

    public List<Feedback> getAllFeedbacks() {
        return feedbackDao.getAllFeedbacks();
    }

    public void updateFeedbackStatus(long feedbackId, String status) {
        feedbackDao.updateStatus(feedbackId, status);
    }
}

