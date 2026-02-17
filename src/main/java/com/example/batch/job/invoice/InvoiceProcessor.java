package com.example.batch.job.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.batch.dto.InvoiceDto;
import com.example.batch.entity.InvoiceEntity;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class InvoiceProcessor implements ItemProcessor<InvoiceEntity, InvoiceDto> {

    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(0.10);

    @Override
    public InvoiceDto process(InvoiceEntity entity) {
        BigDecimal tax = entity.getSubtotal().multiply(TAX_RATE);
        BigDecimal total = entity.getSubtotal().add(tax);

        return InvoiceDto.builder()
                .invoiceNo(entity.getInvoiceNo())
                .customerName(entity.getCustomerName())
                .subtotal(entity.getSubtotal())
                .tax(tax)
                .totalAmount(total)
                .issueDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(30))
                .build();
    }
}
