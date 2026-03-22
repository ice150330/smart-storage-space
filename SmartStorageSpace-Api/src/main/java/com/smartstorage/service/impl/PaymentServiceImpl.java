package com.smartstorage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.dto.CreatePaymentDTO;
import com.smartstorage.entity.Order;
import com.smartstorage.entity.PaymentRecord;
import com.smartstorage.entity.StorageGrid;
import com.smartstorage.mapper.OrderMapper;
import com.smartstorage.mapper.PaymentRecordMapper;
import com.smartstorage.mapper.StorageGridMapper;
import com.smartstorage.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private StorageGridMapper storageGridMapper;

    private static final AtomicLong paymentCounter = new AtomicLong(System.currentTimeMillis() % 100000);

    @Override
    @Transactional
    public Map<String, Object> createPayment(Long userId, CreatePaymentDTO createPaymentDTO) {
        Order order = orderMapper.selectById(createPaymentDTO.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getPaymentStatus() == 1) {
            throw new RuntimeException("订单已支付");
        }

        String paymentNo = generatePaymentNo();

        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setUserId(userId);
        paymentRecord.setOrderId(order.getId());
        paymentRecord.setPaymentNo(paymentNo);
        paymentRecord.setPaymentMethod(createPaymentDTO.getPaymentMethod());
        paymentRecord.setPaymentAmount(order.getTotalAmount());
        paymentRecord.setPaymentStatus(0);
        paymentRecordMapper.insert(paymentRecord);

        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", paymentNo);
        result.put("qrCodeUrl", "weixin://wxpay/bizpayurl?pr=" + paymentNo);
        result.put("payUrl", "https://wx.tenpay.com/cgi-bin/mmpayweb-bin/checkmweb?prepay_id=" + paymentNo);

        return result;
    }

    @Override
    public PaymentRecord getPaymentByOrderId(Long orderId) {
        LambdaQueryWrapper<PaymentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentRecord::getOrderId, orderId);
        wrapper.orderByDesc(PaymentRecord::getPaymentTime);
        return paymentRecordMapper.selectOne(wrapper);
    }

    @Override
    public IPage<PaymentRecord> getPaymentList(Page<PaymentRecord> page, Long userId, Long orderId) {
        LambdaQueryWrapper<PaymentRecord> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(PaymentRecord::getUserId, userId);
        }
        if (orderId != null) {
            wrapper.eq(PaymentRecord::getOrderId, orderId);
        }
        wrapper.orderByDesc(PaymentRecord::getPaymentTime);
        return paymentRecordMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public boolean handlePaymentCallback(String paymentNo, String transactionId) {
        LambdaQueryWrapper<PaymentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentRecord::getPaymentNo, paymentNo);
        PaymentRecord paymentRecord = paymentRecordMapper.selectOne(wrapper);

        if (paymentRecord == null || paymentRecord.getPaymentStatus() == 1) {
            return false;
        }

        paymentRecord.setPaymentStatus(1);
        paymentRecord.setPaymentTime(LocalDateTime.now());
        paymentRecordMapper.updateById(paymentRecord);

        Order order = orderMapper.selectById(paymentRecord.getOrderId());
        if (order != null) {
            order.setPaymentStatus(1);
            order.setOrderStatus("使用中");
            orderMapper.updateById(order);

            StorageGrid grid = storageGridMapper.selectById(order.getGridId());
            if (grid != null) {
                grid.setStatus(1);
                grid.setCurrentUserId(order.getUserId());
                grid.setStartTime(order.getStartTime());
                grid.setEndTime(order.getEndTime());
                storageGridMapper.updateById(grid);
            }
        }

        return true;
    }

    private String generatePaymentNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = paymentCounter.incrementAndGet();
        return "PAY" + date + String.format("%05d", count % 100000);
    }
}
