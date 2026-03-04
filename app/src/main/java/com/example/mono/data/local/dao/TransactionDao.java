package com.example.mono.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mono.data.model.Transaction;

import java.util.Date;
import java.util.List;

@Dao
public interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY transactionDate DESC")
    List<Transaction> getTransactionsForUser(long userId);

    @Query("SELECT * FROM transactions WHERE id = :transactionId")
    Transaction getTransactionById(long transactionId);

    @Insert
    void insertTransaction(Transaction transaction);

    @Update
    void updateTransaction(Transaction transaction);

    @Delete
    void deleteTransaction(Transaction transaction);

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'INCOME'")
    double getTotalIncome(long userId);

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'EXPENSE'")
    double getTotalExpense(long userId);

    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :categoryId")
    int getTransactionCountForCategory(long categoryId);

    @Query("UPDATE transactions SET categoryId = :newCategoryId WHERE categoryId = :oldCategoryId")
    void updateTransactionsCategory(long oldCategoryId, Long newCategoryId);

    /**
     * Bổ sung phương thức còn thiếu để đếm giao dịch theo ngày.
     */
    @Query("SELECT COUNT(*) FROM transactions WHERE userId = :userId AND type = :type AND transactionDate BETWEEN :startDate AND :endDate")
    int getTxnCountByUserAndDate(long userId, String type, Date startDate, Date endDate);
}

