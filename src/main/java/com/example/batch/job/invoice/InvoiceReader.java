package com.example.batch.job.invoice;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.List;

import com.example.batch.entity.InvoiceEntity;
import com.example.batch.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@StepScope
@RequiredArgsConstructor
public class InvoiceReader implements ItemReader<InvoiceEntity> {

    private final InvoiceRepository repository;

    @Value("#{jobParameters['targetYearMonth']}")
    private String targetYearMonth;

    private Iterator<InvoiceEntity> iterator;

    @Override
    public InvoiceEntity read() {
        if (iterator == null) {
            YearMonth ym = YearMonth.parse(targetYearMonth);
            List<InvoiceEntity> list = repository.findByYearMonth(
                    ym.atDay(1), ym.atEndOfMonth());
            iterator = list.iterator();
        }
        return iterator.hasNext() ? iterator.next() : null;
    }
}
