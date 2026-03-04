package com.example.mono.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mono.data.model.Category;

import java.util.List;

@Dao
public interface CategoryDao {

    @Insert
    void insertCategory(Category category);

    @Query("SELECT * FROM categories WHERE userId = 0 ORDER BY name ASC")
    List<Category> getDefaultCategories();

    @Query("SELECT * FROM categories WHERE userId = :userId OR userId = 0 ORDER BY name ASC")
    List<Category> getAllCategoriesForUser(long userId);

    @Query("SELECT * FROM categories WHERE userId = :userId ORDER BY name ASC")
    List<Category> getUserCreatedCategories(long userId);

    @Update
    void updateCategory(Category category);

    @Delete
    void deleteCategory(Category category);

    @Query("SELECT * FROM categories WHERE name = :name AND userId = 0 LIMIT 1")
    Category getCategoryByName(String name);

    @Query("SELECT * FROM categories WHERE id = :categoryId LIMIT 1")
    Category getCategoryById(long categoryId);

    /**
     * Bổ sung phương thức còn thiếu để đếm danh mục của người dùng.
     */
    @Query("SELECT COUNT(*) FROM categories WHERE userId = :userId")
    int getUserCreatedCategoryCount(long userId);
}

