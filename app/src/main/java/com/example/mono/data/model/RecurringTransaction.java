package com.example.mono.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "recurring_transactions",
        foreignKeys = {
                @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "userId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Category.class, parentColumns = "id", childColumns = "categoryId", onDelete = ForeignKey.SET_NULL),
                @ForeignKey(entity = SavingGoal.class, parentColumns = "id", childColumns = "savingGoalId", onDelete = ForeignKey.SET_NULL)
        },
        indices = {@Index("userId"), @Index("categoryId"), @Index("savingGoalId")})
public class RecurringTransaction {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private long userId;
    private String name;
    private String type; // INCOME or EXPENSE
    private double amount;
    private Long categoryId;
    private Long savingGoalId;
    private String frequency; // e.g., "Monthly", "Weekly", "Yearly"
    private Date nextDueDate;
    private boolean isPaidForCurrentPeriod; // Trạng thái đã thanh toán chưa

    public RecurringTransaction() {
    }

    @Ignore
    public RecurringTransaction(long userId, String name, String type, double amount, Long categoryId, Long savingGoalId, String frequency, Date nextDueDate) {
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.amount = amount;
        this.categoryId = categoryId;
        this.savingGoalId = savingGoalId;
        this.frequency = frequency;
        this.nextDueDate = nextDueDate;
        this.isPaidForCurrentPeriod = false; // Mặc định là chưa thanh toán
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getSavingGoalId() {
        return savingGoalId;
    }

    public void setSavingGoalId(Long savingGoalId) {
        this.savingGoalId = savingGoalId;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public Date getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(Date nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public boolean isPaidForCurrentPeriod() {
        return isPaidForCurrentPeriod;
    }

    public void setPaidForCurrentPeriod(boolean paidForCurrentPeriod) {
        isPaidForCurrentPeriod = paidForCurrentPeriod;
    }
}
