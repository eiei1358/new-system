package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.AdminSearchKeywordService;

/**
 * 検索キー管理コントローラー（/admin/search-keys）。
 * <p>一覧・追加・編集・削除・有効／無効切り替えを提供する。</p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminSearchKeywordController {

	private final AdminSearchKeywordService adminSearchKeywordService;

	public AdminSearchKeywordController(AdminSearchKeywordService adminSearchKeywordService) {
		this.adminSearchKeywordService = adminSearchKeywordService;
	}

	/** 一覧。 */
	@GetMapping("/admin/search-keys")
	public String list(Model model) {
		model.addAttribute("keywords", adminSearchKeywordService.findAll());
		return "admin/search_keywords";
	}

	/** 追加フォーム。 */
	@GetMapping("/admin/search-keys/new")
	public String newForm(Model model) {
		model.addAttribute("mode", "create");
		return "admin/search_keyword_form";
	}

	/** 追加処理。 */
	@PostMapping("/admin/search-keys/create")
	public String create(@RequestParam String keyword, RedirectAttributes ra) {
		boolean ok = adminSearchKeywordService.create(keyword);
		if (ok) {
			ra.addFlashAttribute("message", "検索キーを登録しました。");
		} else {
			ra.addFlashAttribute("error", "そのキーワードは既に登録されているか、入力が空です。");
		}
		return "redirect:/admin/search-keys";
	}

	/** 編集フォーム。 */
	@GetMapping("/admin/search-keys/{id}/edit")
	public String editForm(@PathVariable Integer id, Model model) {
		model.addAttribute("mode", "edit");
		model.addAttribute("keyword", adminSearchKeywordService.findById(id));
		return "admin/search_keyword_form";
	}

	/** 更新処理。 */
	@PostMapping("/admin/search-keys/{id}/update")
	public String update(@PathVariable Integer id,
			@RequestParam String keyword,
			@RequestParam Integer status,
			RedirectAttributes ra) {
		adminSearchKeywordService.update(id, keyword, status);
		ra.addFlashAttribute("message", "検索キーを更新しました。");
		return "redirect:/admin/search-keys";
	}

	/** 削除。 */
	@PostMapping("/admin/search-keys/{id}/delete")
	public String delete(@PathVariable Integer id, RedirectAttributes ra) {
		adminSearchKeywordService.delete(id);
		ra.addFlashAttribute("message", "検索キーを削除しました。");
		return "redirect:/admin/search-keys";
	}

	/** 有効化。 */
	@PostMapping("/admin/search-keys/{id}/enable")
	public String enable(@PathVariable Integer id, RedirectAttributes ra) {
		adminSearchKeywordService.enable(id);
		ra.addFlashAttribute("message", "検索キーを有効にしました。");
		return "redirect:/admin/search-keys";
	}

	/** 無効化。 */
	@PostMapping("/admin/search-keys/{id}/disable")
	public String disable(@PathVariable Integer id, RedirectAttributes ra) {
		adminSearchKeywordService.disable(id);
		ra.addFlashAttribute("message", "検索キーを無効にしました。");
		return "redirect:/admin/search-keys";
	}
}
