package com.example.batch.common.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.item.Chunk;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SkipLoggingListener implements SkipListener<Object, Object> {

    @Override
    public void onSkipInRead(Throwable t) {
        log.warn("読み取りスキップ: {}", t.getMessage(), t);
    }

    @Override
    public void onSkipInProcess(Object item, Throwable t) {
        log.warn("加工スキップ: item={}, error={}", item, t.getMessage(), t);
    }

    @Override
    public void onSkipInWrite(Object item, Throwable t) {
        log.warn("書き込みスキップ: item={}, error={}", item, t.getMessage(), t);
    }
}
