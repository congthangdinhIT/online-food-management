package com.asm1.fos_hsf302_gr4.repository;

import com.asm1.fos_hsf302_gr4.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Phải là findByCustomer_Id vì trong Entity Order bạn đặt tên là 'customer'
    List<Order> findByCustomer_IdOrderByCreatedAtDesc(Long customerId);

    // OrderRepository.java
    @Query("SELECT o FROM Order o WHERE EXISTS (SELECT p FROM Payment p WHERE p.order = o)")
    List<Order> findOrdersWithPayment();

}