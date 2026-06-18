package com.example.demo.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.dto.StatisticsResult;
import com.example.demo.entity.Users;
import com.example.demo.form.StatisticsSearchForm;
import com.example.demo.service.StatisticsService;
import com.example.demo.support.LoginUserProvider;

import jakarta.servlet.http.HttpSession;

/**
 * 統計情報閲覧コントローラー（/admin/statistics）。
 * <p>
 * UC-710 の参考実装をベースに、<b>並行開発用のモック認証（role=Integer の仮ユーザ供給）を除去</b>し、
 * 共通ログインのセッション（{@code loginUser}＝{@link Users}）を使用するよう統合した。
 * 権限チェックは {@code AdminAuthAspect}（/admin/**）が行うため、本 Controller では表示に専念する。
 * </p>
 * <p>
 * 集計は {@link StatisticsService} に委譲する。DB未接続でも表示できるよう、既定では
 * {@code StatisticsServiceMock}（{@code @Primary}）が使用される。DB接続版へ切り替える場合は
 * {@code application.properties} に {@code app.use-mock-statistics=false} を設定する。
 * </p>
 *
 * @author 管理者統合担当（原案：UC-710 担当）
 */
@Controller
public class AdminStatisticsController {

	private final StatisticsService statisticsService;

	public AdminStatisticsController(StatisticsService statisticsService) {
		this.statisticsService = statisticsService;
	}

	/** 統計情報画面を表示する。 */
	@GetMapping("/admin/statistics")
	public String statistics(@ModelAttribute("searchForm") StatisticsSearchForm form,
			HttpSession session,
			Model model) {

		Object attr = session.getAttribute(LoginUserProvider.SESSION_KEY_LOGIN_USER);
		if (attr instanceof Users) {
			model.addAttribute("loginUser", attr);
		}

		// 期間未指定（初回表示）の場合は直近6ヶ月を既定とし、画面の日付入力にも反映する
		if (form.getEndDate() == null) {
			form.setEndDate(LocalDate.now());
		}
		if (form.getStartDate() == null) {
			form.setStartDate(form.getEndDate().minusMonths(6));
		}

		StatisticsResult result = statisticsService.getStatistics(form);
		model.addAttribute("result", result);

		// --- ダッシュボード用：カテゴリ別・時系列を並列リストでモデルへ（Chart.js 用） ---
		List<String> categoryLabels = new ArrayList<>();
		List<Long> categoryListings = new ArrayList<>();
		List<Long> categoryDeals = new ArrayList<>();
		result.getCategoryStats().forEach(c -> {
			categoryLabels.add(c.getCategoryName());
			categoryListings.add(c.getListingCount());
			categoryDeals.add(c.getDealCount());
		});
		model.addAttribute("categoryLabels", categoryLabels);
		model.addAttribute("categoryListings", categoryListings);
		model.addAttribute("categoryDeals", categoryDeals);

		List<String> timeLabels = new ArrayList<>();
		List<Long> timeListings = new ArrayList<>();
		List<Long> timeDeals = new ArrayList<>();
		result.getTimeSeries().forEach(p -> {
			timeLabels.add(p.getLabel());
			timeListings.add(p.getListingCount());
			timeDeals.add(p.getDealCount());
		});
		model.addAttribute("timeLabels", timeLabels);
		model.addAttribute("timeListings", timeListings);
		model.addAttribute("timeDeals", timeDeals);

		return "admin/statistics_view";
	}
}
