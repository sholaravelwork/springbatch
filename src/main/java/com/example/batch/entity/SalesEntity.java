package com.example.batch.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_SALES")
@Data
@NoArgsConstructor
public class SalesEntity {

    @Id
    @Column(name = "SALES_ID")
    private Long salesId;

    @Column(name = "CATEGORY")
    private String category;

    @Column(name = "STAFF_CODE")
    private String staffCode;

    @Column(name = "STAFF_NAME")
    private String staffName;

    @Column(name = "AMOUNT")
    private BigDecimal amount;

    @Column(name = "TARGET_AMOUNT")
    private BigDecimal targetAmount;

    @Column(name = "SALE_DATE")
    private LocalDate saleDate;
}
