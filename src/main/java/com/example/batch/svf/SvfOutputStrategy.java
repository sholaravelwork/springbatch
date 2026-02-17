package com.example.batch.svf;

import java.util.Map;

/**
 * SVF出力先の切替インターフェース。
 * PDF出力・プリンタ出力・結合出力など、出力形式を切り替える場合に使用する。
 */
public interface SvfOutputStrategy {

    /**
     * 帳票を出力する。
     *
     * @param formPath       フォームファイルパス
     * @param outputFileName 出力ファイル名
     * @param params         バインドパラメータ
     */
    void output(String formPath, String outputFileName, Map<String, Object> params);

    /**
     * 出力タイプ識別子を返す (例: "PDF", "PRINTER")。
     */
    String getType();
}
