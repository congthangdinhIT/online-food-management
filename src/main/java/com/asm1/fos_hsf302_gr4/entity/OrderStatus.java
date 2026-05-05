package com.asm1.fos_hsf302_gr4.entity;

public enum OrderStatus {
    PENDING,    // Đơn hàng mới đặt
    CONFIRMED,  // Nhân viên đã xác nhận
    SHIPPING,   // đang giao hàng
    COMPLETED,  // Đơn hàng đã hoàn thành
    CANCELLED   // Đơn hàng bị hủy
}
