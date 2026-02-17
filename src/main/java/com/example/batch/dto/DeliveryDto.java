package com.example.batch.dto;

import java.time.LocalDate;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeliveryDto {
    private String slipNo;
    private String customerName;
    private String deliveryAddress;
    private String itemDescription;
    private int quantity;
    private LocalDate shipDate;
}
