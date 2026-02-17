package com.example.batch.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SalesReportDto {
    private String category;
    private String staffName;
    private BigDecimal salesAmount;
    private BigDecimal achievementRate;
}
