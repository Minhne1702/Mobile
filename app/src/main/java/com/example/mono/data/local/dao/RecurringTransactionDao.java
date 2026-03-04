package com.example.mono.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mono.data.model.RecurringTransaction;

import java.util.List;

@Dao
public interface RecurringTransactionDao {

    @Insert
    void insertRecurring(RecurringTransaction recurringTransaction);

    @Update
    void updateRecurring(RecurringTransaction recurringTransaction);

    @Delete
    void deleteRecurring(RecurringTransaction recurringTransaction);

    @Query("SELECT * FROM recurring_transactions WHERE userId = :userId ORDER BY nextDueDate ASC")
    List<RecurringTransaction> getRecurringForUser(long userId);

    @Query("SELECT * FROM recurring_transactions WHERE id = :id")
    RecurringTransaction getRecurringById(long id);
}
