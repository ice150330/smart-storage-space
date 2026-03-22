package com.smartstorage.dto;

import lombok.Data;

@Data
public class CreatePaymentDTO {
    private Long orderId;
    private String paymentMethod;
}
