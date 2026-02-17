package com.example.batch.job.report;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.example.batch.dto.SalesReportDto;
import com.example.batch.entity.SalesEntity;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class SalesReportProcessor implements ItemProcessor<SalesEntity, SalesReportDto> {

    @Override
    public SalesReportDto process(SalesEntity entity) {
        BigDecimal achievementRate = calcAchievementRate(entity);

        return SalesReportDto.builder()
                .category(entity.getCategory())
                .staffName(entity.getStaffName())
                .salesAmount(entity.getAmount())
                .achievementRate(achievementRate)
                .build();
    }

    private BigDecimal calcAchievementRate(SalesEntity entity) {
        if (entity.getTargetAmount() == null
                || entity.getTargetAmount().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return entity.getAmount()
                .divide(entity.getTargetAmount(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(1, RoundingMode.HALF_UP);
    }
}
