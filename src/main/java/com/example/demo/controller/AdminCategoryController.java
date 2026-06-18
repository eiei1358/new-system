package com.example.demo.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.AdminCategoryService;

/**
 * カテゴリ管理コントローラー（/admin/categories）。
 * <p>一覧・追加・編集・削除を提供する。</p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminCategoryController {

	private final AdminCategoryService adminCategoryService;

	public AdminCategoryController(AdminCategoryService adminCategoryService) {
		this.adminCategoryService = adminCategoryService;
	}

	/** 一覧。 */
	@GetMapping("/admin/categories")
	public String list(Model model) {
		model.addAttribute("categories", adminCategoryService.findAll());
		return "admin/categories";
	}

	/** 追加フォーム。 */
	@GetMapping("/admin/categories/new")
	public String newForm(Model model) {
		model.addAttribute("mode", "create");
		return "admin/category_form";
	}

	/** 追加処理。 */
	@PostMapping("/admin/categories/create")
	public String create(@RequestParam String name, RedirectAttributes ra) {
		adminCategoryService.create(name);
		ra.addFlashAttribute("message", "カテゴリを追加しました。");
		return "redirect:/admin/categories";
	}

	/** 編集フォーム。 */
	@GetMapping("/admin/categories/{id}/edit")
	public String editForm(@PathVariable Integer id, Model model) {
		model.addAttribute("mode", "edit");
		model.addAttribute("category", adminCategoryService.findById(id));
		return "admin/category_form";
	}

	/** 更新処理。 */
	@PostMapping("/admin/categories/{id}/update")
	public String update(@PathVariable Integer id,
			@RequestParam String name,
			RedirectAttributes ra) {
		adminCategoryService.update(id, name);
		ra.addFlashAttribute("message", "カテゴリを更新しました。");
		return "redirect:/admin/categories";
	}

	/**
	 * 削除。
	 * <p>
	 * 物品で使用中のカテゴリは削除しない（関連物品は絶対に削除しない）。
	 * 万一 FK 制約違反（{@link DataIntegrityViolationException}）が発生しても、
	 * Whitelabel Error Page を出さず画面にエラーメッセージを表示して一覧へ戻す。
	 * </p>
	 */
	@PostMapping("/admin/categories/{id}/delete")
	public String delete(@PathVariable Integer id, RedirectAttributes ra) {
		try {
			boolean deleted = adminCategoryService.deleteCategory(id);
			if (deleted) {
				ra.addFlashAttribute("message", "カテゴリを削除しました。");
			} else {
				ra.addFlashAttribute("error", "このカテゴリは出品中の物品で使用されているため削除できません。");
			}
		} catch (DataIntegrityViolationException e) {
			ra.addFlashAttribute("error", "このカテゴリは関連データが存在するため削除できません。");
		}
		return "redirect:/admin/categories";
	}
}
