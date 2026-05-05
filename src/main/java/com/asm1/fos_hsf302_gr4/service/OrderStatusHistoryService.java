package com.asm1.fos_hsf302_gr4.service;

import com.asm1.fos_hsf302_gr4.entity.*;
import com.asm1.fos_hsf302_gr4.repository.OrderRepository;
import com.asm1.fos_hsf302_gr4.repository.OrderStatusHistoryRepository;
import com.asm1.fos_hsf302_gr4.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class OrderStatusHistoryService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderStatusHistoryRepository historyRepository;


    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }


    @Transactional
    public void updateOrderItemQuantity(Long orderId, Map<Long, Integer> itemQuantities) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        if (order.getCurrentStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Chỉ có thể sửa số lượng khi đơn hàng ở trạng thái PENDING");
        }

        BigDecimal newTotal = BigDecimal.ZERO;

        for (OrderItem item : order.getOrderItems()) {
            Integer newQty = itemQuantities.get(item.getId());
            if (newQty != null && newQty > 0) {
                item.setQuantity(newQty);
                // Tính tiền: Price * Quantity
                BigDecimal itemTotal = item.getFoodItem().getPrice().multiply(new BigDecimal(newQty));
                newTotal = newTotal.add(itemTotal);
            } else if (newQty != null && newQty <= 0) {
                throw new RuntimeException("Số lượng phải lớn hơn 0");
            }
        }

        order.setTotalAmount(newTotal);
        orderRepository.save(order);
    }

    // Update Status
    public void updateOrderStatus(Long orderId, OrderStatus newStatus, User changedBy,
                                  Integer estMinutes, Integer estSeconds) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Cannot find Order with id: " + orderId));

        order.setCurrentStatus(newStatus);

        if (newStatus == OrderStatus.SHIPPING) {
            order.setShippedAt(LocalDateTime.now());

            int mins = (estMinutes != null) ? estMinutes : 0;
            int secs = (estSeconds != null) ? estSeconds : 0;

            LocalDateTime arrivalTime = LocalDateTime.now()
                    .plusMinutes(mins)
                    .plusSeconds(secs);
            order.setEstimatedArrivalTime(arrivalTime);
        }

        orderRepository.save(order);

        // Create new
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setStatus(newStatus);
        history.setChangedBy(changedBy);
        history.setChangedAt(LocalDateTime.now());

        historyRepository.save(history);
    }

    public Map<String, Object> getOrderStats() {
        List<Order> allOrders = orderRepository.findAll();

        int pending = 0;
        int completed = 0;
        int cancelled = 0;

        for (Order o : allOrders) {
            if (o.getCurrentStatus() == OrderStatus.PENDING) {
                pending++;
            } else if (o.getCurrentStatus() == OrderStatus.COMPLETED) {
                completed++;
            } else if (o.getCurrentStatus() == OrderStatus.CANCELLED) {
                cancelled++;
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", allOrders.size());
        stats.put("pending", pending);
        stats.put("completed", completed);
        stats.put("cancelled", cancelled);

        return stats;
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Cannot find Order with id: " + id));
    }

    public String getPaymentMethodByOrderId(Order order) {
        return historyRepository.findPaymentMethodByOrderId(order.getId());

    }

    public List<Order> getListPaymentOrder() {
        return orderRepository.findOrdersWithPayment();
    }
}
