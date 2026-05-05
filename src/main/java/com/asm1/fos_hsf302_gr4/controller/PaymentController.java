package com.asm1.fos_hsf302_gr4.controller;

import com.asm1.fos_hsf302_gr4.entity.Order;
import com.asm1.fos_hsf302_gr4.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;
    @GetMapping("/{orderId}")
    public String showPaymentPage(@PathVariable Long orderId, Model model) {
        if(paymentService.existsByOrderId(orderId)) {
            return "redirect:/customer/orders/details/" + orderId;
        }
        Order order = paymentService.getOrderById(orderId);
        model.addAttribute("order", order);
        model.addAttribute("methodId", 1);
        return "user/payment";
    }
    @PostMapping("/create")
    public String createPayment(@RequestParam Long orderId, @RequestParam Long methodId, Model model) {

        Order order = paymentService.getOrderById(orderId);
        if (methodId == 1) {
            paymentService.createPayment(orderId, methodId);
            return "redirect:/customer/orders/details/" + orderId;
        }
        String qr = paymentService.generateQRCode(orderId, order.getTotalAmount().doubleValue());
        model.addAttribute("order", order);
        model.addAttribute("methodId", 2);
        model.addAttribute("showQR", true);
        model.addAttribute("qrCode", qr);
        return "user/payment";
    }
    @GetMapping("/check/{orderId}")
    public String checkPayment(@PathVariable Long orderId, Model model) {
        boolean paid = paymentService.isPaid(orderId);
        if (paid) {
            return "redirect:/customer/orders/details/" + orderId;
        }
        Order order = paymentService.getOrderById(orderId);
        String qr = paymentService.generateQRCode(orderId, order.getTotalAmount().doubleValue());
        model.addAttribute("order", order);
        model.addAttribute("methodId", 2);
        model.addAttribute("showQR", true);
        model.addAttribute("qrCode", qr);
        model.addAttribute("error", "Payment not received yet.");
        return "user/payment";
    }

}