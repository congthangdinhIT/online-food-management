package com.asm1.fos_hsf302_gr4.service;

import com.asm1.fos_hsf302_gr4.entity.Order;
import com.asm1.fos_hsf302_gr4.entity.OrderStatus;
import com.asm1.fos_hsf302_gr4.entity.Payment;
import com.asm1.fos_hsf302_gr4.entity.PaymentMethod;
import com.asm1.fos_hsf302_gr4.repository.OrderRepository;
import com.asm1.fos_hsf302_gr4.repository.PaymentMethodRepository;
import com.asm1.fos_hsf302_gr4.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PaymentService {
    private PaymentRepository paymentRepository;
    private OrderRepository orderRepository;
    private PaymentMethodRepository methodRepository;
    private final String bankId = "MB";
    private final String accountNo = "0976858166";


    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository, PaymentMethodRepository paymentMethodRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.methodRepository = paymentMethodRepository;
    }

    @Transactional
    public Payment createPayment(Long orderId, Long methodId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Cannot find order with ID: " + orderId));

        PaymentMethod method = methodRepository.findById(methodId)
                .orElseThrow(() -> new RuntimeException("Invalid payment method"));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(method);
        payment.setPaymentStatus("UNPAID");
        return paymentRepository.save(payment);
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Cannot find order with ID: " + orderId));
    }

    public boolean existsByOrderId(Long orderId) {
        return paymentRepository.existsByOrderId(orderId);
    }

    public String generateQRCode(Long orderId, Double amount) {
        String description = "FOSID" + orderId;
        return String.format("https://img.vietqr.io/image/%s-%s-compact.png?amount=%f&addInfo=%s",
                bankId, accountNo, amount, description);
    }

    @Transactional
    public void processWebHook(String description, Double receivedAmount) {
        if (!description.startsWith("FOSID")) {
            throw new RuntimeException("Invalid payment description");
        }
        Long orderId = Long.parseLong(description.replace("FOSID", ""));
        Long methodId = Long.valueOf(2);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (order != null && order.getTotalAmount().doubleValue() == receivedAmount) {
            Payment payment = paymentRepository.findFirstByOrderIdOrderByIdDesc(orderId)
                    .orElse(new Payment(orderRepository.findById(orderId),methodRepository.findById(methodId)));
            payment.setOrder(order);
            payment.setPaymentStatus("PAID");
            payment.setPaidAt(LocalDateTime.now());
            paymentRepository.save(payment);
        }
    }

    public boolean isPaid(Long orderId) {
        return paymentRepository.existsByOrderIdAndPaymentStatus(orderId, "PAID");
    }

    @Transactional
    public void completeOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        if ("CASH".equalsIgnoreCase(payment.getPaymentMethod().getPaymentName())) {
            payment.setPaymentStatus("PAID");
            payment.setPaidAt(LocalDateTime.now());
            paymentRepository.save(payment);
        }
        order.setCurrentStatus(OrderStatus.COMPLETED);
        orderRepository.save(order);
    }

    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElse(null);
    }
}
