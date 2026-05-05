package com.asm1.fos_hsf302_gr4.service;

import com.asm1.fos_hsf302_gr4.entity.FoodItem;

import java.util.List;

public interface FoodItemService {
    List<FoodItem> getAllFoodItems();
    FoodItem getFoodItemById(Long id);
    void saveFoodItem(FoodItem foodItem);
    void deleteFoodItem(Long id);
    List<FoodItem> getByCategoryId(Long categoryId);
    List<FoodItem> getAllAvailable();
}
