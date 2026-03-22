package com.smartstorage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.dto.CreatePaymentDTO;
import com.smartstorage.entity.PaymentRecord;
import com.smartstorage.security.JwtTokenProvider;
import com.smartstorage.service.PaymentService;
import com.smartstorage.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping
    public Result<Map<String, Object>> createPayment(Authentication authentication, @RequestBody CreatePaymentDTO createPaymentDTO) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        Map<String, Object> result = paymentService.createPayment(userId, createPaymentDTO);
        return Result.success(result);
    }

    @GetMapping("/{paymentNo}/status")
    public Result<Map<String, Object>> getPaymentStatus(@PathVariable String paymentNo) {
        Map<String, Object> result = new HashMap<>();
        result.put("status", 0);
        return Result.success(result);
    }

    @GetMapping
    public Result<Map<String, Object>> getPaymentList(
            Authentication authentication,
            @RequestParam(required = false) Long orderId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        
        Page<PaymentRecord> pageParam = new Page<>(page, pageSize);
        IPage<PaymentRecord> paymentPage = paymentService.getPaymentList(pageParam, userId, orderId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", paymentPage.getRecords());
        result.put("total", paymentPage.getTotal());
        return Result.success(result);
    }

    @PostMapping("/refund")
    public Result<String> applyRefund(@RequestBody Map<String, String> params) {
        return Result.success("退款申请已提交", "退款申请已提交");
    }
}
