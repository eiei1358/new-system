package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 管理者トップ（ダッシュボード）コントローラー。
 * <p>
 * ログイン後の管理者遷移先（{@code /admin/dashboard}）は、実質的なトップ画面である
 * 社員管理（{@code /admin/users}）へリダイレクトする（§24・方法A）。<br>
 * これにより、ログイン直後は「左サイドバーメニュー＋社員管理一覧」が表示される。
 * </p>
 * <p>権限チェック（未ログイン→/login、一般社員→/item-101）は {@code AdminAuthInterceptor} が
 * {@code /admin/**} に対して一括で行う。</p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminDashboardController {

	@GetMapping("/admin/dashboard")
	public String dashboard() {
		return "redirect:/admin/users";
	}
}
