package com.smartstorage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.dto.CreateOrderDTO;
import com.smartstorage.entity.Order;

public interface OrderService {
    Order createOrder(Long userId, CreateOrderDTO createOrderDTO);
    IPage<Order> getOrderList(Page<Order> page, Long userId, String orderStatus, Integer paymentStatus);
    Order getOrderById(Long orderId);
    Order renewOrder(Long orderId, Integer duration);
    boolean cancelOrder(Long orderId);
    boolean updateOrderStatus(Long orderId, String status);
}
