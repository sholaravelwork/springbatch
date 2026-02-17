package com.example.batch.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.boot.autoconfigure.batch.JobLauncherApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * --targetYearMonth=xxx のようにオプション引数として渡された
 * Job パラメータを Spring Batch の JobParameters に変換する。
 */
@Configuration
public class BatchJobLauncherConfig {

    private static final List<String> JOB_PARAM_KEYS =
            List.of("targetYearMonth", "shipDate", "targetMonth");

    @Bean
    public JobLauncherApplicationRunner jobLauncherApplicationRunner(
            JobLauncher jobLauncher,
            JobExplorer jobExplorer,
            JobRepository jobRepository,
            BatchProperties properties) {

        JobLauncherApplicationRunner runner = new JobLauncherApplicationRunner(
                jobLauncher, jobExplorer, jobRepository) {
            @Override
            public void run(ApplicationArguments args) throws Exception {
                List<String> jobArgs = new ArrayList<>(args.getNonOptionArgs());
                for (String key : JOB_PARAM_KEYS) {
                    if (args.containsOption(key)) {
                        jobArgs.add(key + "=" + args.getOptionValues(key).get(0));
                    }
                }
                run(jobArgs.toArray(new String[0]));
            }
        };

        String jobName = properties.getJob().getName();
        if (StringUtils.hasText(jobName)) {
            runner.setJobName(jobName);
        }
        return runner;
    }
}
