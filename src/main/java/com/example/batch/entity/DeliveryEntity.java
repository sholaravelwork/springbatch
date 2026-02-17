package com.example.batch.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_DELIVERY")
@Data
@NoArgsConstructor
public class DeliveryEntity {

    @Id
    @Column(name = "SLIP_NO")
    private String slipNo;

    @Column(name = "CUSTOMER_NAME")
    private String customerName;

    @Column(name = "POSTAL_CODE")
    private String postalCode;

    @Column(name = "PREFECTURE")
    private String prefecture;

    @Column(name = "CITY")
    private String city;

    @Column(name = "STREET")
    private String street;

    @Column(name = "ITEM_DESCRIPTION")
    private String itemDescription;

    @Column(name = "QUANTITY")
    private int quantity;

    @Column(name = "SHIP_DATE")
    private LocalDate shipDate;
}
