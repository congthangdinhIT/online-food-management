package com.asm1.fos_hsf302_gr4.controller;

import com.asm1.fos_hsf302_gr4.entity.Order;
import com.asm1.fos_hsf302_gr4.entity.OrderStatus;
import com.asm1.fos_hsf302_gr4.entity.User;
import com.asm1.fos_hsf302_gr4.service.OrderStatusHistoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/orderprocess")
public class OrderStatusHistoryController {

    @Autowired
    private OrderStatusHistoryService orderService;
    @Autowired
    private OrderStatusHistoryService orderStatusHistoryService;

    @GetMapping("/manage")
    public String showOrderManagement(Model model) {
        model.addAttribute("orders", orderStatusHistoryService.getListPaymentOrder());

        Map<String, Object> stats = orderService.getOrderStats();
        model.addAttribute("totalOrders", stats.get("total"));
        model.addAttribute("pendingCount", stats.get("pending"));
        model.addAttribute("completedCount", stats.get("completed"));
        model.addAttribute("cancelledCount", stats.get("cancelled"));

        model.addAttribute("activePage", "orders");
        model.addAttribute("pageTitle", "Quản lý đơn hàng");

        return "manager/order-management";
    }

    @PostMapping("/update-status")
    public String updateStatus(@RequestParam Long orderId,
                               @RequestParam OrderStatus newStatus,
                               @RequestParam(required = false) Integer estMinutes,
                               @RequestParam(required = false) Integer estSeconds,
                               HttpSession session) {

        User staff = (User) session.getAttribute("user");
        orderService.updateOrderStatus(orderId, newStatus, staff, estMinutes, estSeconds);

        return "redirect:/orderprocess/manage";
    }

    @GetMapping("/detail/{id}")
    public String showOrderDetail(@PathVariable Long id, Model model) {
        Order order = orderService.getOrderById(id);
        String paymentMethod = orderService.getPaymentMethodByOrderId(order);

        model.addAttribute("order", order);
        model.addAttribute("paymentMethod", (paymentMethod != null) ? paymentMethod : "N/A");
        return "manager/order-detail";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            Order order = orderService.getOrderById(id);
            if (order.getCurrentStatus() != OrderStatus.PENDING) {
                ra.addFlashAttribute("error", "Only update Order with status PENDING!");
                return "redirect:/orderprocess/detail/" + id;
            }
            model.addAttribute("order", order);
            return "manager/order-edit";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Not found Order!");
            return "redirect:/orderprocess/manage";
        }
    }

    @PostMapping("/update-items")
    public String updateItems(@RequestParam Long orderId,
                              @RequestParam Map<String, String> allParams,
                              RedirectAttributes ra) {
        try {
            Map<Long, Integer> itemQuantities = new HashMap<>();

            allParams.forEach((key, value) -> {
                if (key.startsWith("itemQuantities[")) {
                    String idStr = key.substring(key.indexOf("[") + 1, key.indexOf("]"));
                    Long itemId = Long.parseLong(idStr);
                    Integer quantity = Integer.parseInt(value);
                    itemQuantities.put(itemId, quantity);
                }
            });
            orderService.updateOrderItemQuantity(orderId, itemQuantities);

            ra.addFlashAttribute("success", "Update successful!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Update failed: " + e.getMessage());
        }
        return "redirect:/orderprocess/detail/" + orderId;
    }
}