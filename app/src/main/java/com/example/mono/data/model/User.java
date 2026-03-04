package com.example.mono.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.Date; // Import Date

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private String fullName;
    private String email;
    private String password;
    private String gender;
    private int age;
    private String phoneNumber;
    private boolean isActive;
    private Date joinDate; // THÊM TRƯỜNG MỚI

    public User() {
    }

    @Ignore
    public User(String fullName, String email, String password, String gender, int age, String phoneNumber, boolean isActive, Date joinDate) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.gender = gender;
        this.age = age;
        this.phoneNumber = phoneNumber;
        this.isActive = isActive;
        this.joinDate = joinDate; // THÊM VÀO CONSTRUCTOR
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public Date getJoinDate() { return joinDate; } // THÊM GETTER
    public void setJoinDate(Date joinDate) { this.joinDate = joinDate; } // THÊM SETTER
}

