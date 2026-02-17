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
@Table(name = "T_INVOICE")
@Data
@NoArgsConstructor
public class InvoiceEntity {

    @Id
    @Column(name = "INVOICE_NO")
    private String invoiceNo;

    @Column(name = "CUSTOMER_CODE")
    private String customerCode;

    @Column(name = "CUSTOMER_NAME")
    private String customerName;

    @Column(name = "SUBTOTAL")
    private BigDecimal subtotal;

    @Column(name = "INVOICE_DATE")
    private LocalDate invoiceDate;

    @Column(name = "STATUS")
    private String status; // "0": 未発行, "1": 発行済
}
