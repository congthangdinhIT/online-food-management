package com.asm1.fos_hsf302_gr4.controller;

import com.asm1.fos_hsf302_gr4.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {
    @Autowired
    private PaymentService paymentService;

    @PostMapping("/bank")
    public ResponseEntity<?> bankWebhook(@RequestBody Map<String, Object> payload) {
        String description = (String) payload.get("description");
        Double amount = Double.valueOf(payload.get("amount").toString());
        paymentService.processWebHook(description, amount);
        return ResponseEntity.ok("received");
    }
}