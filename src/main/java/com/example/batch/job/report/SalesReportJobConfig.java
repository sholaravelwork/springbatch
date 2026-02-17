package com.example.batch.job.report;

import java.util.List;
import java.util.Map;

import com.example.batch.common.exception.SvfPrintException;
import com.example.batch.common.listener.ChunkProgressListener;
import com.example.batch.common.listener.JobCompletionListener;
import com.example.batch.common.tasklet.ParameterValidationTasklet;
import com.example.batch.dto.SalesReportDto;
import com.example.batch.entity.SalesEntity;
import com.example.batch.svf.SvfSessionManager;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class SalesReportJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    @Bean
    public Job salesReportJob(Step salesReportValidateStep,
                              Step salesReportChunkStep,
                              JobCompletionListener jobListener) {
        return new JobBuilder("salesReportJob", jobRepository)
                .listener(jobListener)
                .start(salesReportValidateStep)
                .next(salesReportChunkStep)
                .build();
    }

    @Bean
    public Step salesReportValidateStep() {
        return new StepBuilder("salesReportValidateStep", jobRepository)
                .tasklet(new ParameterValidationTasklet(
                        List.of("targetMonth")), transactionManager)
                .build();
    }

    @Bean
    public Step salesReportChunkStep(JpaPagingItemReader<SalesEntity> salesReportReader,
                                     SalesReportProcessor processor,
                                     SalesReportWriter writer,
                                     SvfSessionManager svfSessionManager,
                                     ChunkProgressListener chunkListener) {
        return new StepBuilder("salesReportChunkStep", jobRepository)
                .<SalesEntity, SalesReportDto>chunk(500, transactionManager)
                .reader(salesReportReader)
                .processor(processor)
                .writer(writer)
                .listener(svfSessionManager)
                .listener(chunkListener)
                .faultTolerant()
                .skipLimit(10)
                .skip(SvfPrintException.class)
                .build();
    }

    @Bean
    @StepScope
    public JpaPagingItemReader<SalesEntity> salesReportReader(
            EntityManagerFactory emf,
            @Value("#{jobParameters['targetMonth']}") String targetMonth) {

        return new JpaPagingItemReaderBuilder<SalesEntity>()
                .name("salesReportReader")
                .entityManagerFactory(emf)
                .queryString("""
                        SELECT s FROM SalesEntity s
                        WHERE FUNCTION('TO_CHAR', s.saleDate, 'YYYY-MM') = :month
                        ORDER BY s.category, s.staffCode
                        """)
                .parameterValues(Map.of("month", targetMonth))
                .pageSize(500)
                .build();
    }
}
