package com.example.batch.job.delivery;

import java.util.LinkedHashMap;
import java.util.Map;

import com.example.batch.dto.DeliveryDto;
import com.example.batch.svf.SvfItemWriter;
import com.example.batch.svf.SvfPrintService;
import org.springframework.stereotype.Component;

@Component
public class DeliveryWriter extends SvfItemWriter<DeliveryDto> {

    private static final String FORM_FILE = "delivery.fpt";

    public DeliveryWriter(SvfPrintService svfPrintService) {
        super(svfPrintService, FORM_FILE);
    }

    @Override
    protected Map<String, Object> toSvfParams(DeliveryDto dto) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("SLIP_NO", dto.getSlipNo());
        params.put("CUSTOMER_NAME", dto.getCustomerName());
        params.put("DELIVERY_ADDRESS", dto.getDeliveryAddress());
        params.put("ITEM_DESCRIPTION", dto.getItemDescription());
        params.put("QUANTITY", dto.getQuantity());
        params.put("SHIP_DATE", dto.getShipDate().toString());
        return params;
    }

    @Override
    protected String buildOutputFileName(DeliveryDto dto) {
        return "delivery_" + dto.getSlipNo() + ".pdf";
    }
}
