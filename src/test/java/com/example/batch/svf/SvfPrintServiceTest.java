package com.example.batch.svf;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import com.example.batch.config.SvfConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

class SvfPrintServiceTest {

    private SvfPrintService svfPrintService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        SvfConfig config = new SvfConfig();
        config.setMode("mock");
        config.setFormDir(tempDir.resolve("forms").toString());
        config.setOutputDir(tempDir.resolve("output").toString());
        config.setServerHost("localhost");
        config.setServerPort(50080);

        svfPrintService = new MockSvfPrintService(config, new ObjectMapper());
    }

    @Test
    void printToPdf_shouldWriteJsonlFile() throws Exception {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("INVOICE_NO", "INV-001");
        params.put("CUSTOMER_NAME", "Test Customer");

        svfPrintService.printToPdf("invoice.fpt", "test_output.pdf", params);

        Path outputFile = tempDir.resolve("output/test_output.jsonl");
        assertThat(outputFile).exists();

        String content = Files.readString(outputFile);
        assertThat(content).contains("\"form\":\"invoice.fpt\"");
        assertThat(content).contains("\"INVOICE_NO\":\"INV-001\"");
    }

    @Test
    void printToPdf_shouldOverwriteOnRerun() throws Exception {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("INVOICE_NO", "INV-001");

        svfPrintService.printToPdf("invoice.fpt", "test_output.pdf", params);
        svfPrintService.printToPdf("invoice.fpt", "test_output.pdf", params);

        Path outputFile = tempDir.resolve("output/test_output.jsonl");
        // 上書きなので1行のみ
        long lineCount = Files.lines(outputFile).count();
        assertThat(lineCount).isEqualTo(1);
    }
}
