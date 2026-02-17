package com.example.batch.job.delivery;

import com.example.batch.common.exception.SvfPrintException;
import com.example.batch.common.listener.ChunkProgressListener;
import com.example.batch.common.listener.JobCompletionListener;
import com.example.batch.dto.DeliveryDto;
import com.example.batch.entity.DeliveryEntity;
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
public class DeliveryJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    @Bean
    public Job deliverySlipJob(Step deliveryChunkStep,
                               JobCompletionListener jobListener) {
        return new JobBuilder("deliverySlipJob", jobRepository)
                .listener(jobListener)
                .start(deliveryChunkStep)
                .build();
    }

    @Bean
    public Step deliveryChunkStep(DeliveryReader reader,
                                  DeliveryProcessor processor,
                                  DeliveryWriter writer,
                                  SvfSessionManager svfSessionManager,
                                  ChunkProgressListener chunkListener) {
        return new StepBuilder("deliveryChunkStep", jobRepository)
                .<DeliveryEntity, DeliveryDto>chunk(100, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .listener(svfSessionManager)
                .listener(chunkListener)
                .faultTolerant()
                .skipLimit(10)
                .skip(SvfPrintException.class)
                .build();
    }
}
