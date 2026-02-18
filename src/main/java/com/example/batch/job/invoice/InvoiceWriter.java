package com.example.batch.job.invoice;

import java.util.LinkedHashMap;
import java.util.Map;

import com.example.batch.dto.InvoiceDto;
import com.example.batch.svf.SvfItemWriter;
import com.example.batch.svf.SvfPrintService;
import org.springframework.stereotype.Component;

@Component
public class InvoiceWriter extends SvfItemWriter<InvoiceDto> {

    private static final String FORM_FILE = "invoice.fpt";

    public InvoiceWriter(SvfPrintService svfPrintService) {
        super(svfPrintService, FORM_FILE);
    }

    @Override
    protected Map<String, Object> toSvfParams(InvoiceDto dto) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("INVOICE_NO", dto.getInvoiceNo());
        params.put("CUSTOMER_NAME", dto.getCustomerName());
        params.put("SUBTOTAL", dto.getSubtotal());
        params.put("TAX", dto.getTax());
        params.put("TOTAL_AMOUNT", dto.getTotalAmount());
        params.put("ISSUE_DATE", dto.getIssueDate().toString());
        params.put("DUE_DATE", dto.getDueDate().toString());
        params.put("REG_NUMBER", dto.getRegistrationNumber());
        return params;
    }

    @Override
    protected String buildOutputFileName(InvoiceDto dto) {
        return "invoice_" + dto.getInvoiceNo() + ".pdf";
    }
}
