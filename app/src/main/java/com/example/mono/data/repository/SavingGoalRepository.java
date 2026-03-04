package com.example.mono.data.repository;

import com.example.mono.data.local.dao.SavingGoalDao;
import com.example.mono.data.model.SavingGoal;

import java.util.List;

public class SavingGoalRepository {
    private final SavingGoalDao savingGoalDao;

    public SavingGoalRepository(SavingGoalDao savingGoalDao) {
        this.savingGoalDao = savingGoalDao;
    }

    public void insertGoal(SavingGoal savingGoal) {
        savingGoalDao.insertGoal(savingGoal);
    }

    public void updateGoal(SavingGoal savingGoal) {
        savingGoalDao.updateGoal(savingGoal);
    }

    public List<SavingGoal> getGoalsForUser(long userId) {
        return savingGoalDao.getGoalsForUser(userId);
    }

    public SavingGoal getGoalById(long goalId) {
        return savingGoalDao.getGoalById(goalId);
    }

    public int getSavingGoalCountByUser(long userId) {
        return savingGoalDao.getSavingGoalCountByUser(userId);
    }
}

