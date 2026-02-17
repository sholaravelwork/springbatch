package com.example.batch.job.delivery;

import java.time.LocalDate;
import java.util.Iterator;
import java.util.List;

import com.example.batch.entity.DeliveryEntity;
import com.example.batch.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@StepScope
@RequiredArgsConstructor
public class DeliveryReader implements ItemReader<DeliveryEntity> {

    private final DeliveryRepository repository;

    @Value("#{jobParameters['shipDate'] ?: T(java.time.LocalDate).now().toString()}")
    private String shipDate;

    private Iterator<DeliveryEntity> iterator;

    @Override
    public DeliveryEntity read() {
        if (iterator == null) {
            LocalDate date = LocalDate.parse(shipDate);
            List<DeliveryEntity> list = repository.findByShipDateOrderBySlipNo(date);
            iterator = list.iterator();
        }
        return iterator.hasNext() ? iterator.next() : null;
    }
}
