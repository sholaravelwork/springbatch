package com.example.batch.job.invoice;

import java.time.YearMonth;

import com.example.batch.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@StepScope
@RequiredArgsConstructor
public class InvoiceStatusUpdateTasklet implements Tasklet {

    private final InvoiceRepository invoiceRepository;

    @Value("#{jobParameters['targetYearMonth']}")
    private String targetYearMonth;

    @Override
    @Transactional
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        YearMonth ym = YearMonth.parse(targetYearMonth);
        int updatedCount = invoiceRepository.updateStatusToIssued(
                ym.atDay(1), ym.atEndOfMonth());
        log.info("請求書ステータス更新完了: {}件を発行済みに更新", updatedCount);
        return RepeatStatus.FINISHED;
    }
}
