package com.example.batch.svf;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;

import com.example.batch.config.SvfConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * SVF jar が無い環境でジョブを完走させるための Mock 実装。
 * 出力内容を JSONL ファイルとして書き出す。
 *
 * <p>冪等性のため、同名ファイルが既に存在する場合は上書き(TRUNCATE)する。
 * これにより Job 再実行時にデータが重複しない。</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "svf", name = "mode", havingValue = "mock", matchIfMissing = true)
public class MockSvfPrintService implements SvfPrintService {

    private final SvfConfig svfConfig;
    private final ObjectMapper objectMapper;

    @Override
    public void printToPdf(String formFileName,
                           String outputFileName,
                           Map<String, Object> params) {

        String jsonlFileName = outputFileName.replaceAll("\\.pdf$", ".jsonl");
        Path outputPath = Paths.get(svfConfig.getOutputDir(), jsonlFileName);

        try {
            Files.createDirectories(outputPath.getParent());

            Map<String, Object> record = new LinkedHashMap<>();
            record.put("form", formFileName);
            record.put("output", outputFileName);
            record.put("params", params);

            String json = objectMapper.writeValueAsString(record);

            // 上書きモード: 再実行時の冪等性を保証
            Files.writeString(outputPath, json + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);

            log.info("[Mock] 帳票出力 → {}", outputPath);

        } catch (IOException e) {
            throw new com.example.batch.common.exception.SvfPrintException(
                    "Mock帳票出力に失敗しました: " + jsonlFileName, e);
        }
    }
}
