package com.asm1.fos_hsf302_gr4.repository;

import com.asm1.fos_hsf302_gr4.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}