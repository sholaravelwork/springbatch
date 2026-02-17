package com.example.batch.common.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JobCompletionListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Job開始: name={}, parameters={}",
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getJobParameters());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        BatchStatus status = jobExecution.getStatus();
        long duration = jobExecution.getEndTime() != null && jobExecution.getStartTime() != null
                ? java.time.Duration.between(jobExecution.getStartTime(), jobExecution.getEndTime()).toMillis()
                : -1;

        if (status == BatchStatus.COMPLETED) {
            log.info("Job完了: name={}, duration={}ms",
                    jobExecution.getJobInstance().getJobName(), duration);
        } else {
            log.error("Job異常終了: name={}, status={}, exceptions={}",
                    jobExecution.getJobInstance().getJobName(),
                    status,
                    jobExecution.getAllFailureExceptions());
        }
    }
}
