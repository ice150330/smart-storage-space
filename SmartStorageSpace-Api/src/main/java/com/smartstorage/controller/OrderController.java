package com.smartstorage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.dto.CreateOrderDTO;
import com.smartstorage.entity.Order;
import com.smartstorage.security.JwtTokenProvider;
import com.smartstorage.service.OrderService;
import com.smartstorage.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping
    public Result<Map<String, Object>> createOrder(Authentication authentication, @RequestBody CreateOrderDTO createOrderDTO) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        Order order = orderService.createOrder(userId, createOrderDTO);
        
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        return Result.success(result);
    }

    @GetMapping
    public Result<Map<String, Object>> getOrderList(
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderStatus,
            @RequestParam(required = false) Integer paymentStatus) {
        
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        Page<Order> pageParam = new Page<>(page, pageSize);
        IPage<Order> orderPage = orderService.getOrderList(pageParam, userId, orderStatus, paymentStatus);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", orderPage.getRecords());
        result.put("total", orderPage.getTotal());
        return Result.success(result);
    }

    @GetMapping("/{orderId}")
    public Result<Order> getOrderById(@PathVariable Long orderId) {
        Order order = orderService.getOrderById(orderId);
        return Result.success(order);
    }

    @PostMapping("/{orderId}/renew")
    public Result<Order> renewOrder(@PathVariable Long orderId, @RequestBody Map<String, Integer> params) {
        Integer duration = params.get("duration");
        Order order = orderService.renewOrder(orderId, duration);
        return Result.success(order);
    }

    @PostMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long orderId) {
        boolean success = orderService.cancelOrder(orderId);
        return success ? Result.success() : Result.error("取消订单失败");
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getAllOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10000") Integer pageSize,
            @RequestParam(required = false) String orderStatus,
            @RequestParam(required = false) Integer paymentStatus) {
        
        Page<Order> pageParam = new Page<>(page, pageSize);
        IPage<Order> orderPage = orderService.getOrderList(pageParam, null, orderStatus, paymentStatus);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", orderPage.getRecords());
        result.put("total", orderPage.getTotal());
        return Result.success(result);
    }

    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateOrderStatus(@PathVariable Long orderId, @RequestParam String status) {
        boolean success = orderService.updateOrderStatus(orderId, status);
        return success ? Result.success() : Result.error("更新状态失败");
    }
}
