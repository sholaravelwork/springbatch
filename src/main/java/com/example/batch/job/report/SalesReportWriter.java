package com.example.batch.job.report;

import java.util.LinkedHashMap;
import java.util.Map;

import com.example.batch.dto.SalesReportDto;
import com.example.batch.svf.SvfItemWriter;
import com.example.batch.svf.SvfPrintService;
import org.springframework.stereotype.Component;

@Component
public class SalesReportWriter extends SvfItemWriter<SalesReportDto> {

    private static final String FORM_FILE = "sales_report.fpt";

    public SalesReportWriter(SvfPrintService svfPrintService) {
        super(svfPrintService, FORM_FILE);
    }

    @Override
    protected Map<String, Object> toSvfParams(SalesReportDto dto) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("CATEGORY", dto.getCategory());
        params.put("STAFF_NAME", dto.getStaffName());
        params.put("SALES_AMOUNT", dto.getSalesAmount());
        params.put("ACHIEVEMENT_RATE", dto.getAchievementRate());
        return params;
    }
}
