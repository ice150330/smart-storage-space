package com.smartstorage.dto;

import lombok.Data;

@Data
public class CreateOrderDTO {
    private Long gridId;
    private String size;
    private Integer duration;
}
