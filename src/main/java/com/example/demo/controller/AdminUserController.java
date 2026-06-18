package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.AdminUserService;

/**
 * 社員情報管理コントローラー（/admin/users）。
 * <p>
 * 一覧・追加・編集・削除・パスワードリセット・利用制限／解除を提供する。
 * DB処理は {@link AdminUserService} に委譲する（Controller に業務処理を書かない）。
 * </p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminUserController {

	private final AdminUserService adminUserService;

	public AdminUserController(AdminUserService adminUserService) {
		this.adminUserService = adminUserService;
	}

	/** 社員一覧。 */
	@GetMapping("/admin/users")
	public String list(Model model) {
		model.addAttribute("users", adminUserService.findAll());
		return "admin/users";
	}

	@GetMapping("/admin/users/new")
	public String newForm(Model model) {
		return "admin/user_create";
	}

	/** 社員追加処理（仮パスワードをランダム生成・暗号化して保存）。 */
	@PostMapping("/admin/users/create")
	public String create(@RequestParam String name,
			@RequestParam String email,
			@RequestParam Integer role,
			@RequestParam String department,
			RedirectAttributes ra) {
		String tempPassword = adminUserService.create(name, email, role, department);
		ra.addFlashAttribute("message", "社員を登録しました。仮パスワードをメール通知しました。");
		ra.addFlashAttribute("tempPassword", tempPassword);
		return "redirect:/admin/users";
	}

	/** 社員編集フォーム。 */
	@GetMapping("/admin/users/{id}/edit")
	public String editForm(@PathVariable Integer id, Model model) {
		model.addAttribute("mode", "edit");
		model.addAttribute("user", adminUserService.findById(id));
		return "admin/user_form";
	}

	/** 社員更新処理。 */
	@PostMapping("/admin/users/{id}/update")
	public String update(@PathVariable Integer id,
			@RequestParam String name,
			@RequestParam String email,
			@RequestParam Integer role,
			@RequestParam String department,
			@RequestParam Integer status,
			RedirectAttributes ra) {
		adminUserService.update(id, name, email, role, department, status);
		ra.addFlashAttribute("message", "社員情報を更新しました。");
		return "redirect:/admin/users";
	}

	/** 社員削除。 */
	@PostMapping("/admin/users/{id}/delete")
	public String delete(@PathVariable Integer id, RedirectAttributes ra) {
		adminUserService.delete(id);
		ra.addFlashAttribute("message", "社員を削除しました。");
		return "redirect:/admin/users";
	}

	/** パスワードリセット。 */
	@PostMapping("/admin/users/{id}/reset-password")
	public String resetPassword(@PathVariable Integer id, RedirectAttributes ra) {
		String tempPassword = adminUserService.resetPassword(id);
		ra.addFlashAttribute("message", "パスワードをリセットしました。仮パスワードをメール通知しました。");
		ra.addFlashAttribute("tempPassword", tempPassword);
		return "redirect:/admin/users";
	}

	/** 利用制限。 */
	@PostMapping("/admin/users/{id}/restrict")
	public String restrict(@PathVariable Integer id, RedirectAttributes ra) {
		adminUserService.restrict(id);
		ra.addFlashAttribute("message", "対象社員を利用制限（無効）にしました。");
		return "redirect:/admin/users";
	}

	/** 利用制限解除。 */
	@PostMapping("/admin/users/{id}/unrestrict")
	public String unrestrict(@PathVariable Integer id, RedirectAttributes ra) {
		adminUserService.unrestrict(id);
		ra.addFlashAttribute("message", "利用制限を解除（有効）にしました。");
		return "redirect:/admin/users";
	}

	@PostMapping("/admin/users/csv")
	public String uploadCsv(@RequestParam("file") MultipartFile file,
			RedirectAttributes ra) {

		int count = adminUserService.importCsv(file);

		ra.addFlashAttribute("message",
				count + "件の社員をCSV登録しました。仮パスワードをメール通知しました。");

		return "redirect:/admin/users";
	}
}
