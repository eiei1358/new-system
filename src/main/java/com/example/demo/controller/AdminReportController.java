package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 旧「通報確認」コントローラー（/admin/reports）。
 * <p>
 * <b>チーム方針</b>により、通報の確認・対応は「不適切コンテンツ監視（/admin/monitor）」へ統合した。
 * 旧URLへのアクセスは互換のため /admin/monitor 系へリダイレクトする（機能の重複を避ける）。
 * </p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminReportController {

	/** 旧通報一覧 → 監視一覧へ。 */
	@GetMapping("/admin/reports")
	public String list() {
		return "redirect:/admin/monitor";
	}

	/** 旧通報詳細 → 監視の通報詳細へ。 */
	@GetMapping("/admin/reports/{id}")
	public String detail(@PathVariable Integer id) {
		return "redirect:/admin/monitor/reports/" + id;
	}
}
