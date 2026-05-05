package com.asm1.fos_hsf302_gr4.service.impl;

import com.asm1.fos_hsf302_gr4.entity.Category;
import com.asm1.fos_hsf302_gr4.repository.CategoryRepository;
import com.asm1.fos_hsf302_gr4.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public List<Category> getAllCategories() { return categoryRepository.findAll(); }

    @Override
    public Category getCategoryById(Long id) { return categoryRepository.findById(id).orElse(null); }

    @Override
    public void saveCategory(Category category) { categoryRepository.save(category); }

    @Override
    public void deleteCategory(Long id) { categoryRepository.deleteById(id); }

    @Override
    public List<Category> getActiveCategories() {
        return categoryRepository.findAll().stream()
                .filter(Category::getIsActive)
                .toList();
    }
    @Override
    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
}
