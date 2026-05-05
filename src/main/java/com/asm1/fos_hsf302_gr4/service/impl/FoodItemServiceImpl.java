package com.asm1.fos_hsf302_gr4.service.impl;

import com.asm1.fos_hsf302_gr4.entity.Category;
import com.asm1.fos_hsf302_gr4.entity.FoodItem;
import com.asm1.fos_hsf302_gr4.repository.CategoryRepository;
import com.asm1.fos_hsf302_gr4.repository.FoodItemRepository;
import com.asm1.fos_hsf302_gr4.service.FoodItemService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FoodItemServiceImpl implements FoodItemService {
    @Autowired
    private FoodItemRepository foodItemRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public List<FoodItem> getAllFoodItems() {
        return foodItemRepository.findAll();
    }

    @Override
    public FoodItem getFoodItemById(Long id) {
        return foodItemRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void saveFoodItem(FoodItem foodItem) {
        if (foodItem.getCategory() != null && foodItem.getCategory().getId() != null) {
            Category cat = categoryRepository.findById(foodItem.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Category không tồn tại!"));
            foodItem.setCategory(cat);
        }
        foodItemRepository.save(foodItem);
    }

    @Override
    public void deleteFoodItem(Long id) {
        foodItemRepository.deleteById(id);
    }

    @Override
    public List<FoodItem> getAllAvailable() {
        return foodItemRepository.findByIsAvailableTrue().stream()
                .filter(item -> item.getCategory() != null && item.getCategory().getIsActive())
                .collect(Collectors.toList());
    }

    @Override
    public List<FoodItem> getByCategoryId(Long categoryId) {
        return foodItemRepository.findByCategoryId(categoryId).stream()
                .filter(item -> item.isAvailable() && item.getCategory() != null && item.getCategory().getIsActive())
                .collect(Collectors.toList());
    }
}