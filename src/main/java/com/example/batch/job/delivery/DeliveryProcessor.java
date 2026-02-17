package com.example.batch.job.delivery;

import com.example.batch.dto.DeliveryDto;
import com.example.batch.entity.DeliveryEntity;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class DeliveryProcessor implements ItemProcessor<DeliveryEntity, DeliveryDto> {

    @Override
    public DeliveryDto process(DeliveryEntity entity) {
        return DeliveryDto.builder()
                .slipNo(entity.getSlipNo())
                .customerName(entity.getCustomerName())
                .deliveryAddress(formatAddress(entity))
                .itemDescription(entity.getItemDescription())
                .quantity(entity.getQuantity())
                .shipDate(entity.getShipDate())
                .build();
    }

    private String formatAddress(DeliveryEntity e) {
        return e.getPostalCode() + " "
                + e.getPrefecture()
                + e.getCity()
                + e.getStreet();
    }
}
