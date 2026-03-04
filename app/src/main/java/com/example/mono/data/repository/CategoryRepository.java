package com.example.mono.data.repository;

import com.example.mono.data.local.dao.CategoryDao;
import com.example.mono.data.model.Category;

import java.util.List;

public class CategoryRepository {

    private final CategoryDao categoryDao;

    public CategoryRepository(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public List<Category> getDefaultCategories() {
        return categoryDao.getDefaultCategories();
    }

    public List<Category> getUserCreatedCategories(long userId) {
        return categoryDao.getUserCreatedCategories(userId);
    }

    public List<Category> getAllCategoriesForUser(long userId) {
        return categoryDao.getAllCategoriesForUser(userId);
    }

    public void insertCategory(Category category) {
        categoryDao.insertCategory(category);
    }

    public void updateCategory(Category category) {
        categoryDao.updateCategory(category);
    }

    public void deleteCategory(Category category) {
        categoryDao.deleteCategory(category);
    }

    public Category getCategoryByName(String name) {
        return categoryDao.getCategoryByName(name);
    }

    public Category getCategoryById(long categoryId) {
        return categoryDao.getCategoryById(categoryId);
    }

    public int getUserCreatedCategoryCount(long userId) {
        return categoryDao.getUserCreatedCategoryCount(userId);
    }
}

