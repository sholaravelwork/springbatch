package com.example.batch.job.invoice;

import java.util.List;

import com.example.batch.common.exception.SvfPrintException;
import com.example.batch.common.listener.ChunkProgressListener;
import com.example.batch.common.listener.JobCompletionListener;
import com.example.batch.common.listener.SkipLoggingListener;
import com.example.batch.common.tasklet.ParameterValidationTasklet;
import com.example.batch.dto.InvoiceDto;
import com.example.batch.entity.InvoiceEntity;
import com.example.batch.svf.SvfSessionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class InvoiceJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    @Bean
    public Job invoiceOutputJob(Step invoiceValidateStep,
                                Step invoiceChunkStep,
                                Step invoiceStatusUpdateStep,
                                JobCompletionListener jobListener) {
        return new JobBuilder("invoiceOutputJob", jobRepository)
                .listener(jobListener)
                .start(invoiceValidateStep)
                .next(invoiceChunkStep)
                .next(invoiceStatusUpdateStep)
                .build();
    }

    @Bean
    public Step invoiceValidateStep() {
        return new StepBuilder("invoiceValidateStep", jobRepository)
                .tasklet(new ParameterValidationTasklet(
                        List.of("targetYearMonth")), transactionManager)
                .build();
    }

    @Bean
    public Step invoiceChunkStep(InvoiceReader reader,
                                 InvoiceProcessor processor,
                                 InvoiceWriter writer,
                                 SvfSessionManager svfSessionManager,
                                 ChunkProgressListener chunkListener,
                                 SkipLoggingListener skipListener) {
        return new StepBuilder("invoiceChunkStep", jobRepository)
                .<InvoiceEntity, InvoiceDto>chunk(100, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .listener(svfSessionManager)
                .listener(chunkListener)
                .faultTolerant()
                .skipLimit(10)
                .skip(SvfPrintException.class)
                .listener(skipListener)
                .build();
    }

    @Bean
    public Step invoiceStatusUpdateStep(InvoiceStatusUpdateTasklet tasklet) {
        return new StepBuilder("invoiceStatusUpdateStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .build();
    }
}
