package com.example.demo.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.dto.StatisticsResult;
import com.example.demo.form.StatisticsSearchForm;
import com.example.demo.service.StatisticsService;

/**
 * 統計情報閲覧コントローラー（/admin/statistics）。
 * <p>
 * チーム方針に合わせ、日別／月別（{@code period}）の出品数を含む統計を表示する。
 * 権限チェックは {@code AdminAuthInterceptor}（/admin/**）が行う。
 * </p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminStatisticsController {

	private final StatisticsService statisticsService;

	public AdminStatisticsController(StatisticsService statisticsService) {
		this.statisticsService = statisticsService;
	}

	/** 統計情報画面を表示する。 */
	@GetMapping("/admin/statistics")
	public String statistics(@ModelAttribute("searchForm") StatisticsSearchForm form, Model model) {

		// period 未指定時は日別をデフォルトにする
		if (form.getPeriod() == null || form.getPeriod().isBlank()) {
			form.setPeriod("daily");
		}

		StatisticsResult result = statisticsService.getStatistics(form);
		model.addAttribute("result", result);
		// HTMLのテーブル表示用に timeSeries を直接渡す（model名は timeSeries に統一）
		model.addAttribute("timeSeries", result.getTimeSeries());

		// --- グラフ用の並列リスト ---
		List<String> categoryLabels = new ArrayList<>();
		List<Long> categoryCounts = new ArrayList<>();
		result.getCategoryStats().forEach(c -> {
			categoryLabels.add(c.getCategoryName());
			categoryCounts.add(c.getListingCount());
		});
		model.addAttribute("categoryLabels", categoryLabels);
		model.addAttribute("categoryCounts", categoryCounts);

		List<String> timeLabels = new ArrayList<>();
		List<Long> timeCounts = new ArrayList<>();
		result.getTimeSeries().forEach(p -> {
			timeLabels.add(p.getLabel());
			timeCounts.add(p.getCount());
		});
		model.addAttribute("timeLabels", timeLabels);
		model.addAttribute("timeCounts", timeCounts);

		return "admin/statistics";
	}
}
