package com.asm1.fos_hsf302_gr4.repository;

import com.asm1.fos_hsf302_gr4.entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    List<FoodItem> findByCategoryId(Long categoryId);

    List<FoodItem> findByNameContainingIgnoreCase(String keyword);

    List<FoodItem> findTop3ByIsAvailableTrue();

    List<FoodItem> findByIsAvailableTrue();
}
