package com.asm1.fos_hsf302_gr4.service;

import com.asm1.fos_hsf302_gr4.entity.Order;
import java.util.List;

public interface OrderService {
    List<Order> getRecentOrdersByUser(Long userId);
}