package com.example.batch.svf;

import java.util.Map;

/**
 * SVF帳票出力サービスのインタフェース。
 * 実装を切り替えることで、SVF jar 無しでの開発 (Mock) と
 * 本番SVF出力 (Real) を共存させる。
 */
public interface SvfPrintService {

    /**
     * 単一レコードの帳票を出力する。
     *
     * @param formFileName   フォームファイル名 (例: "invoice.fpt")
     * @param outputFileName 出力ファイル名 (例: "invoice_20240101.pdf")
     * @param params         フォームにバインドするパラメータ
     */
    void printToPdf(String formFileName,
                    String outputFileName,
                    Map<String, Object> params);
}
