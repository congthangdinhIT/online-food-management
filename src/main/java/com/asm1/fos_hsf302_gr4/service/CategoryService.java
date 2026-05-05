package com.asm1.fos_hsf302_gr4.service;


import com.asm1.fos_hsf302_gr4.entity.Category;

import java.util.List;

public interface CategoryService {
    List<Category> getAllCategories();
    List<Category> getActiveCategories();
    Category getCategoryById(Long id);
    void saveCategory(Category category);
    void deleteCategory(Long id);
    boolean existsByName(String name);
}
