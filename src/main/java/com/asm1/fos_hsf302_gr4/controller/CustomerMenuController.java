package com.asm1.fos_hsf302_gr4.controller;

import com.asm1.fos_hsf302_gr4.entity.CartItem;
import com.asm1.fos_hsf302_gr4.entity.FoodItem;
import com.asm1.fos_hsf302_gr4.entity.Order;
import com.asm1.fos_hsf302_gr4.entity.User;
import com.asm1.fos_hsf302_gr4.repository.FoodItemRepository;
import com.asm1.fos_hsf302_gr4.repository.UserRepository; // Thêm repo này để lấy user giả lập
import com.asm1.fos_hsf302_gr4.service.CategoryService;
import com.asm1.fos_hsf302_gr4.service.FoodItemService;
import com.asm1.fos_hsf302_gr4.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/menu")
public class CustomerMenuController {

    @Autowired private FoodItemService foodItemService;
    @Autowired private CategoryService categoryService;
    @Autowired private FoodItemRepository foodItemRepository;
    @Autowired private OrderService orderService;
    @Autowired private UserRepository userRepository; // Tiêm để mock user nếu cần

    @GetMapping
    public String showMenu(
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model, HttpSession session) {

        model.addAttribute("categoryId", categoryId);
        model.addAttribute("type", type);
        model.addAttribute("categories", categoryService.getActiveCategories());
        model.addAttribute("activePage", "menu"); // Để sidebar biết mục nào đang chọn

        List<FoodItem> items;
        boolean isFilterMode = false;

        if (categoryId != null) {
            items = foodItemService.getByCategoryId(categoryId);
            isFilterMode = true;
        } else if (type != null && !type.isEmpty()) {
            items = foodItemService.getAllAvailable().stream()
                    .filter(item -> "drink".equals(type) ? item.isDrink() : !item.isDrink())
                    .collect(Collectors.toList());
            isFilterMode = true;
        } else if (keyword != null && !keyword.isEmpty()) {
            items = foodItemRepository.findByNameContainingIgnoreCase(keyword);
            isFilterMode = true;
        } else {
            items = foodItemService.getAllAvailable();
        }

        User currentUser = (User) session.getAttribute("user");

        if (currentUser != null && currentUser.getId() != null) {
            model.addAttribute("isLoggedIn", true); // Thêm flag kiểm tra đăng nhập
            model.addAttribute("user", currentUser);
            model.addAttribute("orders", orderService.getRecentOrdersByUser(currentUser.getId()));
        } else {
            model.addAttribute("isLoggedIn", false);
            User guest = new User();
            guest.setFullName("Khách");
            model.addAttribute("user", guest);
            model.addAttribute("orders", new ArrayList<Order>());
        }

        // 4. Đẩy dữ liệu hiển thị ra Model
        model.addAttribute("foodItems", items);
        model.addAttribute("isFilterMode", isFilterMode);
        model.addAttribute("keyword", keyword); // Giữ lại từ khóa trong ô search
        model.addAttribute("bestSellers", foodItemRepository.findTop3ByIsAvailableTrue());
        model.addAttribute("userAvatar", "https://cdn-icons-png.flaticon.com/512/1144/1144760.png");

        // 5. Đồng bộ giỏ hàng
        model.addAttribute("cartSize", getCartSize(session));
        return "user/customer-menu";
    }
    private int getCartSize(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) return 0;
        return cart.stream().mapToInt(CartItem::getQuantity).sum();
    }
}