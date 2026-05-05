package com.asm1.fos_hsf302_gr4.repository;

import com.asm1.fos_hsf302_gr4.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {

    // Giả sử Entity của bạn tên là Payment và PaymentMethod
    @Query("SELECT p.paymentMethod.paymentName FROM Payment p WHERE p.order.id = :orderId")
    String findPaymentMethodByOrderId(@Param("orderId") Long orderId);
}