package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.entity.Users;
import com.example.demo.support.LoginUserProvider;

import jakarta.servlet.http.HttpSession;

/**
 * 管理者トップ（ダッシュボード）コントローラー。
 * <p>各管理機能（社員管理・カテゴリ・NGキーワード・監視・統計）への起点。</p>
 *
 * <p>権限チェック（未ログイン→/login、一般社員→不可）は {@code AdminAuthAspect} が
 * {@code /admin/**} に対して一括で行う。</p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminDashboardController {

	@GetMapping("/admin/dashboard")
	public String dashboard(HttpSession session, Model model) {
		Object attr = session.getAttribute(LoginUserProvider.SESSION_KEY_LOGIN_USER);
		if (attr instanceof Users) {
			model.addAttribute("loginUser", attr);
		}
		return "admin/dashboard";
	}
}
