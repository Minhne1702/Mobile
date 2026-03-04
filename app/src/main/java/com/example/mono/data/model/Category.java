package com.example.mono.data.model;

import androidx.room.Entity;
// import androidx.room.ForeignKey; // ĐÃ GỠ BỎ
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "categories",
        // ĐÃ GỠ BỎ RÀNG BUỘC FOREIGN KEY
        indices = {@Index("userId")})
public class Category {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private String iconName;
    // Sử dụng long (kiểu nguyên thủy) và 0L cho danh mục mặc định
    private long userId;

    public Category() {}

    @Ignore
    public Category(String name, String iconName, long userId) {
        this.name = name;
        this.iconName = iconName;
        this.userId = userId;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
}

