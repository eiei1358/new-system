package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.AdminNgKeywordService;

/**
 * NGキーワード管理コントローラー（/admin/ngwords）。
 * <p>一覧・追加・編集・削除・有効／無効切り替えを提供する。</p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminNgKeywordController {

	private final AdminNgKeywordService adminNgKeywordService;

	public AdminNgKeywordController(AdminNgKeywordService adminNgKeywordService) {
		this.adminNgKeywordService = adminNgKeywordService;
	}

	/** 一覧。 */
	@GetMapping("/admin/ngwords")
	public String list(Model model) {
		model.addAttribute("keywords", adminNgKeywordService.findAll());
		return "admin/ngwords";
	}

	/** 追加フォーム。 */
	@GetMapping("/admin/ngwords/new")
	public String newForm(Model model) {
		model.addAttribute("mode", "create");
		return "admin/ngword_form";
	}

	/** 追加処理。 */
	@PostMapping("/admin/ngwords/create")
	public String create(@RequestParam String keyword,
			@RequestParam Integer type,
			RedirectAttributes ra) {
		adminNgKeywordService.create(keyword, type);
		ra.addFlashAttribute("message", "NGキーワードを登録しました。");
		return "redirect:/admin/ngwords";
	}

	/** 編集フォーム。 */
	@GetMapping("/admin/ngwords/{id}/edit")
	public String editForm(@PathVariable Integer id, Model model) {
		model.addAttribute("mode", "edit");
		model.addAttribute("keyword", adminNgKeywordService.findById(id));
		return "admin/ngword_form";
	}

	/** 更新処理。 */
	@PostMapping("/admin/ngwords/{id}/update")
	public String update(@PathVariable Integer id,
			@RequestParam String keyword,
			@RequestParam Integer type,
			RedirectAttributes ra) {
		adminNgKeywordService.update(id, keyword, type);
		ra.addFlashAttribute("message", "NGキーワードを更新しました。");
		return "redirect:/admin/ngwords";
	}

	/** 削除。 */
	@PostMapping("/admin/ngwords/{id}/delete")
	public String delete(@PathVariable Integer id, RedirectAttributes ra) {
		adminNgKeywordService.delete(id);
		ra.addFlashAttribute("message", "NGキーワードを削除しました。");
		return "redirect:/admin/ngwords";
	}

	/** 有効化。 */
	@PostMapping("/admin/ngwords/{id}/enable")
	public String enable(@PathVariable Integer id, RedirectAttributes ra) {
		adminNgKeywordService.enable(id);
		ra.addFlashAttribute("message", "NGキーワードを有効にしました。");
		return "redirect:/admin/ngwords";
	}

	/** 無効化。 */
	@PostMapping("/admin/ngwords/{id}/disable")
	public String disable(@PathVariable Integer id, RedirectAttributes ra) {
		adminNgKeywordService.disable(id);
		ra.addFlashAttribute("message", "NGキーワードを無効にしました。");
		return "redirect:/admin/ngwords";
	}
}
