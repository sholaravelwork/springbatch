package com.example.batch.job.invoice;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class InvoiceJobListener implements JobExecutionListener {

    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
            String targetMonth = jobExecution.getJobParameters().getString("targetYearMonth");
            log.info("請求書出力Job完了: targetYearMonth={}, writeCount={}",
                    targetMonth,
                    jobExecution.getStepExecutions().stream()
                            .mapToLong(s -> s.getWriteCount())
                            .sum());
        }
    }
}
