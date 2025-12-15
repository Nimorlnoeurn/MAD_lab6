package com.example.myapplication.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.myapplication.models.Category;
import java.util.List;

@Dao
public interface CategoryDao {
    @Insert
    void insert(Category category);

    @Query("SELECT * FROM categories ORDER BY name ASC")
    List<Category> getAllCategories();

    // Add this method for better duplicate checking
    @Query("SELECT COUNT(*) FROM categories WHERE LOWER(name) = LOWER(:name)")
    int countByName(String name);

    @Delete
    void delete(Category category);
}