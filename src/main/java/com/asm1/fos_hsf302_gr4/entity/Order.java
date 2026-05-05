package com.asm1.fos_hsf302_gr4.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "delivery_address", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_status", length = 50)
    private OrderStatus currentStatus = OrderStatus.PENDING; // PENDING, CONFIRMED,SHIPPING, COMPLETED, CANCELLED

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "shipped_at")
    private LocalDateTime shippedAt; // Thời điểm thực tế bắt đầu giao hàng

    @Column(name = "estimated_arrival_time")
    private LocalDateTime estimatedArrivalTime; // Mốc thời gian dự kiến giao tới nơi (ví dụ: shippedAt + 15 phút)

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems;
}
