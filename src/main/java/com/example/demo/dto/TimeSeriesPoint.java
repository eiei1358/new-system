package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 時系列集計の1点（1期間＝1点）。
 * <p>
 * チーム方針：日別／月別の出品数を表示する。<br>
 * {@code label} は 日別＝{@code yyyy-MM-dd}、月別＝{@code yyyy-MM} 形式。
 * {@code count} はその期間の出品数。
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeSeriesPoint {

    /** 期間ラベル（日別 "2026-06-19" / 月別 "2026-06"） */
    private String label;

    /** その期間の出品数 */
    private Long count;
}
