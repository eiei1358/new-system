package com.example.demo.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.demo.entity.Users;
import com.example.demo.support.LoginUserProvider;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 管理者画面（/admin/**）専用の認可インターセプタ。
 * <p>
 * 要件「8. 権限チェック」に対応し、次の2段階を行う。
 * </p>
 * <ol>
 *   <li><b>ログインチェック</b>：未ログインなら {@code /login} へリダイレクト</li>
 *   <li><b>管理者権限チェック</b>：一般社員（role≠管理者）なら一般トップ {@code /item-101} へ</li>
 * </ol>
 * <p>
 * 認証情報は共通セッション {@code loginUser}（{@link Users}）を参照し、管理者判定は
 * {@code Users.isAdmin()}（role が「管理者」）で行う。
 * </p>
 * <p>
 * 【設計メモ】参考実装（master_ayu_passmukouka）は AOP（{@code LoginCheckAspect}）で
 * 全コントローラを横断していたが、(1) 統合先のビルド構成（追加依存 spring-boot-starter-aop の
 * 解決不可）を壊さない、(2) ユーザー側コントローラに一切影響を与えない、という方針から、
 * 適用範囲を {@code /admin/**} に限定できる HandlerInterceptor として実装した。
 * 役割（ログインチェック／管理者権限チェック）は AOP 案と同一。
 * </p>
 *
 * @author 管理者統合担当
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {

		HttpSession session = request.getSession(false);
		Object loginUser = (session == null)
				? null
				: session.getAttribute(LoginUserProvider.SESSION_KEY_LOGIN_USER);

		// 1. ログインチェック
		if (!(loginUser instanceof Users)) {
			response.sendRedirect(request.getContextPath() + "/login");
			return false;
		}

		// 2. 管理者権限チェック
		if (!((Users) loginUser).isAdmin()) {
			response.sendRedirect(request.getContextPath() + "/item-101");
			return false;
		}

		return true;
	}
}
