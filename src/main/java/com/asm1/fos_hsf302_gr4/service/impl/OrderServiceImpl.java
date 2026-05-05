package com.asm1.fos_hsf302_gr4.service.impl;

import com.asm1.fos_hsf302_gr4.entity.Order;
import com.asm1.fos_hsf302_gr4.repository.OrderRepository;
import com.asm1.fos_hsf302_gr4.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public List<Order> getRecentOrdersByUser(Long userId) {
        // Lấy danh sách đơn hàng của khách hàng và giới hạn 5 đơn gần nhất
        return orderRepository.findByCustomer_IdOrderByCreatedAtDesc(userId)
                .stream()
                .limit(5)
                .collect(Collectors.toList());
    }
}