package com.asm1.fos_hsf302_gr4.controller;

import com.asm1.fos_hsf302_gr4.entity.Order;
import com.asm1.fos_hsf302_gr4.entity.Payment;
import com.asm1.fos_hsf302_gr4.entity.User;
import com.asm1.fos_hsf302_gr4.service.OrderHistoryService;
import com.asm1.fos_hsf302_gr4.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/customer/orders")
public class OrderHistoryController {

    @Autowired
    private OrderHistoryService orderHistoryService;
    @Autowired
    private PaymentService paymentService;

    @GetMapping("/history")
    public String showOrderHistory(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Order> orders = orderHistoryService.getOrdersByCustomerId(user.getId());
        model.addAttribute("orders", orders);
        return "user/order_history";
    }

    @GetMapping("/details/{id}")
    public String showOrderDetails(@PathVariable Long id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Order order = orderHistoryService.getOrderById(id);
        if (!order.getCustomer().getId().equals(user.getId()) &&
                !"MANAGER".equalsIgnoreCase(user.getRole().getRoleName())) {
            return "redirect:/menu";
        }
        Payment payment = paymentService.getPaymentByOrderId(id);
        model.addAttribute("order", order);
        model.addAttribute("payment", payment);

        return "user/order_details";
    }

    @PostMapping("/cancel/{id}")
    public String cancelOrder(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        try {
            orderHistoryService.cancelOrder(id, user.getId());
            redirectAttributes.addFlashAttribute("message", "Order #" + id + " has been cancelled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/customer/orders/history";
    }

    @PostMapping("/complete/{id}")
    public String confirmCompletion(@PathVariable Long id) {
        paymentService.completeOrder(id);
        return "redirect:/customer/orders/details/" + id;
    }
}
