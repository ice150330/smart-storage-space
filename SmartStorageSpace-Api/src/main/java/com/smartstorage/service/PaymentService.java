package com.smartstorage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.dto.CreatePaymentDTO;
import com.smartstorage.entity.Order;
import com.smartstorage.entity.PaymentRecord;

import java.util.Map;

public interface PaymentService {
    Map<String, Object> createPayment(Long userId, CreatePaymentDTO createPaymentDTO);
    PaymentRecord getPaymentByOrderId(Long orderId);
    IPage<PaymentRecord> getPaymentList(Page<PaymentRecord> page, Long userId, Long orderId);
    boolean handlePaymentCallback(String paymentNo, String transactionId);
}
