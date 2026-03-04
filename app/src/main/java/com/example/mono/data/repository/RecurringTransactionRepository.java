package com.example.mono.data.repository;

import com.example.mono.data.local.dao.RecurringTransactionDao;
import com.example.mono.data.model.RecurringTransaction;

import java.util.List;

public class RecurringTransactionRepository {
    private final RecurringTransactionDao dao;

    public RecurringTransactionRepository(RecurringTransactionDao dao) {
        this.dao = dao;
    }

    public List<RecurringTransaction> getRecurringForUser(long userId) {
        return dao.getRecurringForUser(userId);
    }

    public RecurringTransaction getRecurringById(long id) {
        return dao.getRecurringById(id);
    }

    public void insertRecurring(RecurringTransaction recurring) {
        dao.insertRecurring(recurring);
    }

    public void updateRecurring(RecurringTransaction recurring) {
        dao.updateRecurring(recurring);
    }

    public void deleteRecurring(RecurringTransaction recurring) {
        dao.deleteRecurring(recurring);
    }
}
