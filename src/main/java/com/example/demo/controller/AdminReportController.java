package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.AdminReportService;

/**
 * 通報確認コントローラー（/admin/reports）。
 * <p>通報の一覧・詳細・対応状況更新を提供する。</p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminReportController {

	private final AdminReportService adminReportService;

	public AdminReportController(AdminReportService adminReportService) {
		this.adminReportService = adminReportService;
	}

	/** 通報一覧（任意で status 絞り込み）。 */
	@GetMapping("/admin/reports")
	public String list(@RequestParam(required = false) Integer status, Model model) {
		if (status != null) {
			model.addAttribute("reports", adminReportService.findByStatus(status));
		} else {
			model.addAttribute("reports", adminReportService.findAll());
		}
		model.addAttribute("status", status);
		return "admin/reports";
	}

	/** 通報詳細。 */
	@GetMapping("/admin/reports/{id}")
	public String detail(@PathVariable Integer id, Model model) {
		model.addAttribute("report", adminReportService.findById(id));
		return "admin/report_detail";
	}

	/** 対応状況の更新。 */
	@PostMapping("/admin/reports/{id}/status")
	public String updateStatus(@PathVariable Integer id,
			@RequestParam Integer status,
			RedirectAttributes ra) {
		adminReportService.updateStatus(id, status);
		ra.addFlashAttribute("message", "通報の対応状況を更新しました。");
		return "redirect:/admin/reports/" + id;
	}
}
