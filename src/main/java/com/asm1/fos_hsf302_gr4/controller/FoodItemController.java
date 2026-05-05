package com.asm1.fos_hsf302_gr4.controller;


import com.asm1.fos_hsf302_gr4.entity.Category;
import com.asm1.fos_hsf302_gr4.entity.FoodItem;
import com.asm1.fos_hsf302_gr4.entity.User;
import com.asm1.fos_hsf302_gr4.service.CategoryService;
import com.asm1.fos_hsf302_gr4.service.FoodItemService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/manager/menu/food-items")
public class FoodItemController {
    @Autowired private FoodItemService foodItemService;
    @Autowired private CategoryService categoryService;

    @GetMapping
    public String list(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"MANAGER".equals(user.getRole().getRoleName()))) {
            return "redirect:/login";
        }
        model.addAttribute("items", foodItemService.getAllFoodItems());
        return "manager/food-item-list";
    }
    @GetMapping("/add")
    public String showAddForm(Model model) {
        List<Category> categories = categoryService.getAllCategories();

        if (categories.isEmpty()) {
            return "redirect:/manager/menu/categories/add";
        }
        FoodItem newItem = new FoodItem();
        newItem.setCategory(new Category());

        model.addAttribute("foodItem", newItem);
        model.addAttribute("categories", categories);
        return "manager/food-item-form";
    }
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("foodItem") FoodItem foodItem,
                       BindingResult result,
                       Model model) { // Đã loại bỏ tham số imageFile
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "manager/food-item-form";
        }

        foodItemService.saveFoodItem(foodItem);
        return "redirect:/manager/menu/food-items";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        FoodItem item = foodItemService.getFoodItemById(id);
        if (item == null) {
            return "redirect:/manager/menu/food-items";
        }
        model.addAttribute("foodItem", item);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "manager/food-item-form";
    }
    @GetMapping("/delete/{id}")
    public String deleteFoodItem(@PathVariable("id") Long id) {
        FoodItem item = foodItemService.getFoodItemById(id);
        if (item != null) {
            item.setAvailable(false);
            foodItemService.saveFoodItem(item);
        }
        return "redirect:/manager/menu/food-items";
    }
}