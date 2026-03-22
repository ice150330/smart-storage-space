package com.smartstorage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment_record")
public class PaymentRecord implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long orderId;
    private String paymentNo;
    private String paymentMethod;
    private BigDecimal paymentAmount;
    private Integer paymentStatus;
    private LocalDateTime paymentTime;
    private String refundNo;
    private BigDecimal refundAmount;
    private LocalDateTime refundTime;
}
