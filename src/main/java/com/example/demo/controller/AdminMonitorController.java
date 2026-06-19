package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Report;
import com.example.demo.service.AdminMonitorService;

/**
 * 不適切コンテンツ監視コントローラー（/admin/monitor）。
 * <p>
 * <b>チーム方針</b>：通報（reports）された物品・メッセージ・取引トラブルを一覧／詳細で確認し、
 * 対応状況（未対応／対応中／対応済み）を更新する。物品通報では対象物品を
 * 「管理者削除済み（status=9）」にできる（物理削除しない）。
 * </p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminMonitorController {

	private final AdminMonitorService adminMonitorService;

	public AdminMonitorController(AdminMonitorService adminMonitorService) {
		this.adminMonitorService = adminMonitorService;
	}

	/** 通報一覧（任意で status 絞り込み）。 */
	@GetMapping("/admin/monitor")
	public String monitor(@RequestParam(required = false) Integer status, Model model) {
		model.addAttribute("reports", adminMonitorService.findReports(status));
		model.addAttribute("status", status);
		return "admin/monitor";
	}

	/** 通報詳細（target_type に応じて対象データも表示）。 */
	@GetMapping("/admin/monitor/reports/{id}")
	public String reportDetail(@PathVariable Integer id, Model model) {
		Report report = adminMonitorService.findReport(id);
		model.addAttribute("report", report);

		Integer type = report.getTargetType();
		Integer targetId = report.getTargetId();
		if (type != null && type == 0) {
			model.addAttribute("item", adminMonitorService.findItem(targetId).orElse(null));
		} else if (type != null && type == 1) {
			model.addAttribute("message", adminMonitorService.findMessage(targetId).orElse(null));
		} else if (type != null && type == 2) {
			model.addAttribute("transaction", adminMonitorService.findTransaction(targetId).orElse(null));
		}
		return "admin/monitor_report_detail";
	}

	/** 通報の対応状況を更新。 */
	@PostMapping("/admin/monitor/reports/{id}/status")
	public String updateStatus(@PathVariable Integer id,
			@RequestParam Integer status,
			RedirectAttributes ra) {
		adminMonitorService.updateReportStatus(id, status);
		ra.addFlashAttribute("message", "通報の対応状況を更新しました。");
		return "redirect:/admin/monitor/reports/" + id;
	}

	/**
	 * 物品通報（target_type=0）に対する物品の管理者削除（status=9・非表示）。
	 * <p>物理削除は行わない。あわせて通報を「対応済み」にする。</p>
	 */
	@PostMapping("/admin/monitor/reports/{id}/hide-item")
	public String hideItem(@PathVariable Integer id,
			@RequestParam Integer itemId,
			RedirectAttributes ra) {
		boolean ok = adminMonitorService.hideItem(itemId);
		if (ok) {
			adminMonitorService.updateReportStatus(id, 2);
			ra.addFlashAttribute("message", "対象物品を管理者削除済み（非表示）にし、通報を対応済みにしました。");
		} else {
			ra.addFlashAttribute("error", "対象物品が見つかりませんでした。");
		}
		return "redirect:/admin/monitor/reports/" + id;
	}
}
