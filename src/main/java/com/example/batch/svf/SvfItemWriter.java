package com.example.batch.svf;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

/**
 * SVF帳票出力の抽象基底Writer。
 * 各JobのWriterはこのクラスを継承し、toSvfParams()を実装する。
 */
public abstract class SvfItemWriter<T> implements ItemWriter<T> {

    protected final SvfPrintService svfPrintService;
    protected final String formFileName;

    protected SvfItemWriter(SvfPrintService svfPrintService, String formFileName) {
        this.svfPrintService = svfPrintService;
        this.formFileName = formFileName;
    }

    @Override
    public final void write(Chunk<? extends T> chunk) {
        for (T item : chunk.getItems()) {
            Map<String, Object> params = toSvfParams(item);
            String outputFileName = buildOutputFileName(item);
            svfPrintService.printToPdf(formFileName, outputFileName, params);
        }
    }

    /**
     * DTO から SVF パラメータマップに変換する。サブクラスで実装する。
     */
    protected abstract Map<String, Object> toSvfParams(T item);

    /**
     * 出力ファイル名を生成する。必要に応じてオーバーライドする。
     */
    protected String buildOutputFileName(T item) {
        return formFileName.replace(".fpt", "_")
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "_" + System.nanoTime() + ".pdf";
    }
}
