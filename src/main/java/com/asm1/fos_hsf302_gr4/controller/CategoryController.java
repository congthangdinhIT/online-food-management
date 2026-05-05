package com.asm1.fos_hsf302_gr4.controller;


import com.asm1.fos_hsf302_gr4.entity.Category;
import com.asm1.fos_hsf302_gr4.entity.User;
import com.asm1.fos_hsf302_gr4.service.CategoryService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/manager/menu/categories")
public class CategoryController {
    @Autowired private CategoryService categoryService;

    @GetMapping
    public String list(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || (!"MANAGER".equals(user.getRole().getRoleName()))) {
            return "redirect:/login";
        }
        model.addAttribute("categories", categoryService.getAllCategories());
        return "manager/category-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("category", new Category());
        return "manager/category-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.getCategoryById(id));
        return "manager/category-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("category") Category category, BindingResult result) {
        if (result.hasErrors()) return "manager/category-form";
        boolean nameExists = categoryService.existsByName(category.getName());
        if (category.getId() == null) {
            if (nameExists) {
                result.rejectValue("name", "error.category", "Tên danh mục này đã tồn tại!");
                return "manager/category-form";
            }
        } else {
            Category oldCategory = categoryService.getCategoryById(category.getId());
            if (!oldCategory.getName().equalsIgnoreCase(category.getName()) && nameExists) {
                result.rejectValue("name", "error.category", "Tên danh mục này đã được sử dụng bởi loại khác!");
                return "manager/category-form";
            }
        }

        categoryService.saveCategory(category);
        return "redirect:/manager/menu/categories";
    }


    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        if (category != null) {
            category.setIsActive(false);
            categoryService.saveCategory(category);
        }
        return "redirect:/manager/menu/categories";
    }
}