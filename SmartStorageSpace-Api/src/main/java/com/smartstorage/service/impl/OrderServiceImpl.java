package com.smartstorage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.dto.CreateOrderDTO;
import com.smartstorage.entity.Order;
import com.smartstorage.entity.StorageGrid;
import com.smartstorage.mapper.OrderMapper;
import com.smartstorage.mapper.StorageGridMapper;
import com.smartstorage.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private StorageGridMapper storageGridMapper;

    private static final AtomicLong orderCounter = new AtomicLong(System.currentTimeMillis() % 100000);

    @Override
    @Transactional
    public Order createOrder(Long userId, CreateOrderDTO createOrderDTO) {
        StorageGrid grid = storageGridMapper.selectById(createOrderDTO.getGridId());
        if (grid == null) {
            throw new RuntimeException("格子不存在");
        }
        if (grid.getStatus() != 0) {
            throw new RuntimeException("格子不可用");
        }

        BigDecimal totalAmount = grid.getRentPrice().multiply(new BigDecimal(createOrderDTO.getDuration()));

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setGridId(createOrderDTO.getGridId());
        order.setSize(createOrderDTO.getSize());
        order.setDuration(createOrderDTO.getDuration());
        order.setTotalAmount(totalAmount);
        order.setPaymentStatus(0);
        order.setOrderStatus("待支付");
        order.setStartTime(LocalDateTime.now());
        order.setEndTime(LocalDateTime.now().plusDays(createOrderDTO.getDuration()));
        order.setCreateTime(LocalDateTime.now());

        orderMapper.insert(order);
        return order;
    }

    @Override
    public IPage<Order> getOrderList(Page<Order> page, Long userId, String orderStatus, Integer paymentStatus) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(Order::getUserId, userId);
        }
        if (orderStatus != null && !orderStatus.isEmpty()) {
            wrapper.eq(Order::getOrderStatus, orderStatus);
        }
        if (paymentStatus != null) {
            wrapper.eq(Order::getPaymentStatus, paymentStatus);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return orderMapper.selectPage(page, wrapper);
    }

    @Override
    public Order getOrderById(Long orderId) {
        return orderMapper.selectById(orderId);
    }

    @Override
    @Transactional
    public Order renewOrder(Long orderId, Integer duration) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"使用中".equals(order.getOrderStatus())) {
            throw new RuntimeException("订单状态不正确");
        }

        StorageGrid grid = storageGridMapper.selectById(order.getGridId());
        BigDecimal newAmount = grid.getRentPrice().multiply(new BigDecimal(duration));

        order.setDuration(order.getDuration() + duration);
        order.setTotalAmount(order.getTotalAmount().add(newAmount));
        order.setEndTime(order.getEndTime().plusDays(duration));
        order.setUpdateTime(LocalDateTime.now());

        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public boolean cancelOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return false;
        }

        if ("待支付".equals(order.getOrderStatus())) {
            order.setOrderStatus("已取消");
            orderMapper.updateById(order);
            return true;
        }

        if ("使用中".equals(order.getOrderStatus())) {
            StorageGrid grid = storageGridMapper.selectById(order.getGridId());
            if (grid != null) {
                grid.setStatus(0);
                grid.setCurrentUserId(null);
                grid.setStartTime(null);
                grid.setEndTime(null);
                storageGridMapper.updateById(grid);
            }

            long usedDays = java.time.Duration.between(order.getStartTime(), LocalDateTime.now()).toDays();
            BigDecimal refundAmount = order.getTotalAmount()
                    .subtract(grid.getRentPrice().multiply(new BigDecimal(Math.max(usedDays, 1))));

            order.setOrderStatus("已退订");
            order.setRefundAmount(refundAmount.compareTo(BigDecimal.ZERO) > 0 ? refundAmount : BigDecimal.ZERO);
            order.setRefundTime(LocalDateTime.now());
            orderMapper.updateById(order);
            return true;
        }

        return false;
    }

    @Override
    public boolean updateOrderStatus(Long orderId, String status) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return false;
        }
        order.setOrderStatus(status);
        return orderMapper.updateById(order) > 0;
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = orderCounter.incrementAndGet();
        return "ORD" + date + String.format("%05d", count % 100000);
    }
}
