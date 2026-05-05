package com.asm1.fos_hsf302_gr4.repository;

import com.asm1.fos_hsf302_gr4.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findFirstByOrderIdOrderByIdDesc(Long orderId);

    boolean existsByOrderId(Long orderId);

    boolean existsByOrderIdAndPaymentStatus(Long orderId, String paymentStatus);

    Optional<Payment> findByOrderId(Long orderId);
}