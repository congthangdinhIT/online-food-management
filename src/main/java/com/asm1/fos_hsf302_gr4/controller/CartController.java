package com.asm1.fos_hsf302_gr4.controller;

import com.asm1.fos_hsf302_gr4.entity.*;
import com.asm1.fos_hsf302_gr4.repository.OrderRepository;
import com.asm1.fos_hsf302_gr4.repository.UserRepository;
import com.asm1.fos_hsf302_gr4.service.FoodItemService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired private FoodItemService foodItemService;
    @Autowired private OrderRepository orderRepository;
    @Autowired private UserRepository userRepository;

    /**
     * Hiển thị giỏ hàng
     */
    @GetMapping
    public String viewCart(HttpSession session, Model model, RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            ra.addFlashAttribute("error", "Please login to view your cart.");
            return "redirect:/login";
        }

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new ArrayList<>();

        // Tính tổng tiền chính xác để hiển thị
        BigDecimal total = cart.stream()
                .map(item -> item.getFoodItem().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        model.addAttribute("user", user);
        return "user/cart";
    }

    /**
     * Thêm món ăn
     */
    @PostMapping("/add")
    public String addToCart(@RequestParam Long foodId, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            ra.addFlashAttribute("error", "Please login to add items to your cart!");
            return "redirect:/login";
        }

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new ArrayList<>();

        FoodItem food = foodItemService.getFoodItemById(foodId);
        if (food != null) {
            Optional<CartItem> existingItem = cart.stream()
                    .filter(item -> item.getFoodItem().getId().equals(foodId))
                    .findFirst();
            if (existingItem.isPresent()) {
                existingItem.get().setQuantity(existingItem.get().getQuantity() + 1);
            } else {
                cart.add(new CartItem(food, 1));
            }
            ra.addFlashAttribute("success", food.getName() + " added to cart!");
        }
        session.setAttribute("cart", cart);
        return "redirect:/menu";
    }

    /**
     * Cập nhật số lượng
     */
    @PostMapping("/update")
    public String updateQuantity(@RequestParam Long foodId, @RequestParam int quantity, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("user") == null) return "redirect:/login";

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart != null) {
            cart.stream()
                    .filter(item -> item.getFoodItem().getId().equals(foodId))
                    .findFirst()
                    .ifPresent(item -> {
                        item.setQuantity(Math.max(1, quantity));
                    });
            session.setAttribute("cart", cart);
        }
        return "redirect:/cart";
    }

    /**
     * Xóa món ăn
     */
    @PostMapping("/remove")
    public String removeItem(@RequestParam Long foodId, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("user") == null) return "redirect:/login";

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart != null) {
            cart.removeIf(item -> item.getFoodItem().getId().equals(foodId));
            session.setAttribute("cart", cart);
        }
        return "redirect:/cart";
    }

    /**
     * Xác nhận đơn hàng - Tập trung vào deliveryAddress
     */
    @PostMapping("/submit")
    public String submitOrder(
            @RequestParam(value = "paymentMethod", required = false, defaultValue = "WAITING_CONFIRM") String paymentMethod,
            @RequestParam("deliveryAddress") String deliveryAddress, // Nhận từ textarea trong HTML
            HttpSession session,
            RedirectAttributes ra) {

        User user = (User) session.getAttribute("user");
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        // 1. Kiểm tra session và giỏ hàng rỗng
        if (user == null) {
            ra.addFlashAttribute("error", "Your session has expired. Please login again.");
            return "redirect:/login";
        }
        if (cart == null || cart.isEmpty()) {
            ra.addFlashAttribute("error", "Your cart is empty.");
            return "redirect:/cart";
        }

        // 2. Kiểm tra tính hợp lệ của địa chỉ (NVARCHAR MAX)
        if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) {
            ra.addFlashAttribute("error", "Delivery address is required to place an order.");
            return "redirect:/cart";
        }

        try {
            // 3. Khởi tạo Order
            Order order = new Order();
            order.setCustomer(user);
            order.setDeliveryAddress(deliveryAddress); // Gán địa chỉ từ form vào Order
            order.setCurrentStatus(OrderStatus.PENDING);
            order.setCreatedAt(LocalDateTime.now());

            // 4. Xử lý danh sách món ăn và tính tổng tiền
            List<OrderItem> orderItems = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;

            for (CartItem ci : cart) {
                OrderItem oi = new OrderItem();
                oi.setOrder(order);
                oi.setFoodItem(ci.getFoodItem());
                oi.setQuantity(ci.getQuantity());
                // Lưu giá tại thời điểm đặt để tránh thay đổi giá menu sau này
                oi.setPriceAtOrder(ci.getFoodItem().getPrice());

                totalAmount = totalAmount.add(oi.getPriceAtOrder().multiply(BigDecimal.valueOf(oi.getQuantity())));
                orderItems.add(oi);
            }

            order.setTotalAmount(totalAmount);
            order.setOrderItems(orderItems);

            // 5. Lưu vào database
            Order savedOrder = orderRepository.save(order);

            // 6. Dọn dẹp session
            session.removeAttribute("cart");

            ra.addFlashAttribute("success", "Order placed successfully! Order ID: #" + savedOrder.getId());

            // Chuyển hướng đến trang thanh toán hoặc chi tiết đơn hàng
            return "redirect:/payment/" + savedOrder.getId();

        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error processing order: " + e.getMessage());
            return "redirect:/cart";
        }
    }
}