package com.example.batch.common.tasklet;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

@Slf4j
@RequiredArgsConstructor
public class ParameterValidationTasklet implements Tasklet {

    private final List<String> requiredParams;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        JobParameters params = chunkContext.getStepContext()
                .getStepExecution()
                .getJobParameters();

        for (String paramName : requiredParams) {
            String value = params.getString(paramName);
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(
                        "必須パラメータが未指定です: " + paramName);
            }
            log.info("パラメータ検証OK: {}={}", paramName, value);
        }

        return RepeatStatus.FINISHED;
    }
}
