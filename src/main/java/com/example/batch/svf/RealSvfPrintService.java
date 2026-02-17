package com.example.batch.svf;

import java.util.Map;

import com.example.batch.common.exception.SvfPrintException;
import com.example.batch.config.SvfConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * SVF for Java API を使用した本番実装。
 * SVF jar 入手後に実装を完成させる。
 *
 * <p>有効化: application.yml で svf.mode=svf に設定する。</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "svf", name = "mode", havingValue = "svf")
public class RealSvfPrintService implements SvfPrintService {

    private final SvfConfig svfConfig;

    @Override
    public void printToPdf(String formFileName,
                           String outputFileName,
                           Map<String, Object> params) {

        String formPath = svfConfig.getFormDir() + "/" + formFileName;
        String outputPath = svfConfig.getOutputDir() + "/" + outputFileName;

        // TODO: SVF for Java API 実装 (jar 入手後)
        // SvfOutput svf = new SvfOutput();
        // svf.setFormPath(formPath);
        // svf.setOutputType(SvfOutputType.PDF);
        // svf.setOutputPath(outputPath);
        // SvfRecord record = svf.createRecord();
        // params.forEach(record::setField);
        // svf.output(record);

        throw new SvfPrintException(
                "SVF実装は未完了です。svf.mode=mock に切り替えてください。form=" + formPath);
    }
}
