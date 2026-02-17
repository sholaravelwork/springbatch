package com.example.batch.repository;

import java.time.LocalDate;
import java.util.List;

import com.example.batch.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, String> {

    @Query("""
            SELECT i FROM InvoiceEntity i
            WHERE i.invoiceDate BETWEEN :startDate AND :endDate
              AND i.status = '0'
            ORDER BY i.customerCode, i.invoiceNo
            """)
    List<InvoiceEntity> findByYearMonth(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Modifying
    @Query("""
            UPDATE InvoiceEntity i SET i.status = '1'
            WHERE i.invoiceDate BETWEEN :startDate AND :endDate
              AND i.status = '0'
            """)
    int updateStatusToIssued(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
