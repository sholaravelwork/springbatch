package com.example.batch.svf;

import com.example.batch.config.SvfConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.stereotype.Component;

/**
 * SVFセッションのライフサイクルをStep単位で管理する。
 * Step開始時にSVFサーバへの接続を確立し、Step終了時にクローズする。
 *
 * TODO: SVF for Java の実際のAPI に合わせてセッション管理を実装する
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SvfSessionManager implements StepExecutionListener {

    private final SvfConfig svfConfig;

    @Override
    public void beforeStep(StepExecution stepExecution) {
        log.info("SVFセッション開始: step={}, host={}:{}",
                stepExecution.getStepName(),
                svfConfig.getServerHost(),
                svfConfig.getServerPort());
        // TODO: SVFサーバ接続の確立
        // svfConnection = SvfConnectionFactory.create(svfConfig.getServerHost(), svfConfig.getServerPort());
    }

    @Override
    public org.springframework.batch.core.ExitStatus afterStep(StepExecution stepExecution) {
        log.info("SVFセッション終了: step={}", stepExecution.getStepName());
        // TODO: SVFサーバ接続のクローズ
        // svfConnection.close();
        return null;
    }
}
