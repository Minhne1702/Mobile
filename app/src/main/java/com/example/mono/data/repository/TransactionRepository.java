package com.example.mono.data.repository;

import com.example.mono.data.local.dao.TransactionDao;
import com.example.mono.data.model.FinancialSummary;
import com.example.mono.data.model.Transaction;

import java.util.Date;
import java.util.List;

public class TransactionRepository {

    private final TransactionDao transactionDao;

    public TransactionRepository(TransactionDao transactionDao) {
        this.transactionDao = transactionDao;
    }

    public List<Transaction> getTransactionsForUser(long userId) {
        return transactionDao.getTransactionsForUser(userId);
    }

    public Transaction getTransactionById(long transactionId) {
        return transactionDao.getTransactionById(transactionId);
    }

    public void insertTransaction(Transaction transaction) {
        transactionDao.insertTransaction(transaction);
    }

    public void updateTransaction(Transaction transaction) {
        transactionDao.updateTransaction(transaction);
    }

    public void deleteTransaction(Transaction transaction) {
        transactionDao.deleteTransaction(transaction);
    }

    public FinancialSummary getFinancialSummary(long userId) {
        double totalIncome = transactionDao.getTotalIncome(userId);
        double totalExpense = transactionDao.getTotalExpense(userId);
        return new FinancialSummary(totalIncome - totalExpense, totalIncome, totalExpense);
    }

    public int getTransactionCountForCategory(long categoryId) {
        return transactionDao.getTransactionCountForCategory(categoryId);
    }

    public void updateTransactionsCategory(long oldCategoryId, Long newCategoryId) {
        transactionDao.updateTransactionsCategory(oldCategoryId, newCategoryId);
    }

    public int getTxnCountByUserAndDate(long userId, String type, Date startDate, Date endDate) {
        return transactionDao.getTxnCountByUserAndDate(userId, type, startDate, endDate);
    }
}

