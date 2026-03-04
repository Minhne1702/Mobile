package com.example.mono.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mono.data.model.SavingGoal;

import java.util.List;

@Dao
public interface SavingGoalDao {

    @Insert
    void insertGoal(SavingGoal savingGoal);

    @Update
    void updateGoal(SavingGoal savingGoal);

    @Query("SELECT * FROM saving_goals WHERE userId = :userId ORDER BY goalName ASC")
    List<SavingGoal> getGoalsForUser(long userId);

    @Query("SELECT * FROM saving_goals WHERE id = :goalId")
    SavingGoal getGoalById(long goalId);

    /**
     * Bổ sung phương thức còn thiếu để đếm mục tiêu tiết kiệm.
     */
    @Query("SELECT COUNT(*) FROM saving_goals WHERE userId = :userId")
    int getSavingGoalCountByUser(long userId);
}

