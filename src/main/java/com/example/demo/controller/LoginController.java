package com.example.demo.controller;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Users;
import com.example.demo.repository.UsersRepository;
import com.example.demo.service.AuthService;
import com.example.demo.service.MailService;
import com.example.demo.support.LoginUserProvider;

@Controller
public class LoginController {

	private final AuthService authService;
	private final UsersRepository usersRepository;
	private final MailService mailService;
	private final PasswordEncoder passwordEncoder;

	public LoginController(
			AuthService authService,
			UsersRepository usersRepository,
			MailService mailService,
			PasswordEncoder passwordEncoder) {

		this.authService = authService;
		this.usersRepository = usersRepository;
		this.mailService = mailService;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping("/")
	public String index() {
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String loginForm() {
		return "login";
	}

	@PostMapping("/login")
	public String login(
			@RequestParam String email,
			@RequestParam String password,
			HttpSession session,
			Model model) {

		// メールでユーザを特定（存在しない場合は通常のログイン失敗メッセージ）
		Users user = usersRepository.findByEmail(email).orElse(null);
		if (user == null) {
			model.addAttribute("error", "メールアドレスまたはパスワードが違います。");
			return "login";
		}

		// 既に無効状態のアカウントはログインさせない
		if (user.getStatus() == null || user.getStatus() != 0) {
			model.addAttribute("error", "このアカウントは無効です。");
			return "login";
		}

		// パスワード照合
		boolean authenticated = authService.authenticate(email, password).isPresent();

		if (!authenticated) {
			// ログイン失敗：連続失敗回数を加算し、3回以上で無効化
			int failCount = (user.getLogin_fail_count() == null ? 0 : user.getLogin_fail_count()) + 1;
			user.setLogin_fail_count(failCount);

			if (failCount >= 3) {
				user.setStatus(1); // 無効化
				usersRepository.save(user);
				model.addAttribute("error", "ログインに3回失敗したため、アカウントを無効化しました。");
			} else {
				usersRepository.save(user);
				model.addAttribute("error", "メールアドレスまたはパスワードが違います。");
			}
			return "login";
		}

		// ログイン成功：前回ログイン日時を退避し、login_at を更新、失敗回数をリセット
		LocalDateTime previousLoginAt = user.getLogin_at();
		user.setLogin_fail_count(0);
		user.setLogin_at(LocalDateTime.now());
		usersRepository.save(user);

		session.setAttribute(LoginUserProvider.SESSION_KEY_LOGIN_USER, user);
		session.setAttribute("previousLoginAt", previousLoginAt);

		if (needsPasswordChange(user)) {
			return "redirect:/change-password";
		}

		if (user.isAdmin()) {
			return "redirect:/admin/dashboard";
		}

		return "redirect:/item-101";
	}

	@GetMapping("/change-password")
	public String changePasswordForm(HttpSession session) {

		Object attr = session.getAttribute(LoginUserProvider.SESSION_KEY_LOGIN_USER);

		if (!(attr instanceof Users)) {
			return "redirect:/login";
		}

		return "change_password";
	}

	@PostMapping("/change-password")
	public String changePassword(
			@RequestParam String newPassword,
			@RequestParam String confirmPassword,
			HttpSession session,
			Model model) {

		Object attr = session.getAttribute(LoginUserProvider.SESSION_KEY_LOGIN_USER);

		if (!(attr instanceof Users)) {
			return "redirect:/login";
		}

		if (!newPassword.equals(confirmPassword)) {
			model.addAttribute("error", "確認用パスワードが一致しません。");
			return "change_password";
		}

		Users loginUser = (Users) attr;

		Users user = usersRepository.findById(loginUser.getUser_id())
				.orElseThrow();

		user.setPassword(passwordEncoder.encode(newPassword));
		user.setTemporary_password(false);
		user.setLast_password_change(LocalDateTime.now());

		usersRepository.save(user);

		session.setAttribute(LoginUserProvider.SESSION_KEY_LOGIN_USER, user);

		if (user.isAdmin()) {
			return "redirect:/admin/dashboard";
		}

		return "redirect:/item-101";
	}

	@GetMapping("/forgot-password")
	public String forgotPasswordForm() {
		return "forgot_password";
	}

	@PostMapping("/forgot-password/reset")
	public String resetPassword(
			@RequestParam String email,
			Model model) {

		Users user = usersRepository.findByEmail(email).orElse(null);

		if (user == null) {
			model.addAttribute("error", "入力されたメールアドレスのユーザは存在しません。");
			return "forgot_password";
		}

		String tempPassword = generateTempPassword();

		user.setPassword(passwordEncoder.encode(tempPassword));
		user.setTemporary_password(true);
		user.setLast_password_change(LocalDateTime.now());
		user.setStatus(0);            // 無効状態を解除（UC003 A-1）
		user.setLogin_fail_count(0);  // ログイン失敗回数をリセット

		usersRepository.save(user);

		mailService.sendTemporaryPasswordMail(
				user.getEmail(),
				user.getName(),
				tempPassword);

		model.addAttribute("message", "仮パスワードをメールで送信しました。");

		return "forgot_password";
	}

	private boolean needsPasswordChange(Users user) {

		if (Boolean.TRUE.equals(user.getTemporary_password())) {
			return true;
		}

		if (user.getLast_password_change() == null) {
			return true;
		}

		return user.getLast_password_change()
				.isBefore(LocalDateTime.now().minusMonths(3));
	}

	private String generateTempPassword() {
		String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
				+ "abcdefghijklmnopqrstuvwxyz"
				+ "0123456789";

		SecureRandom random = new SecureRandom();
		StringBuilder password = new StringBuilder();

		for (int i = 0; i < 10; i++) {
			int index = random.nextInt(chars.length());
			password.append(chars.charAt(index));
		}

		return password.toString();
	}

	@GetMapping("/users")
	public String kanrisha(HttpSession session, Model model) {

		Object attr = session.getAttribute(LoginUserProvider.SESSION_KEY_LOGIN_USER);

		if (!(attr instanceof Users) || !((Users) attr).isAdmin()) {
			return "redirect:/login";
		}

		model.addAttribute("loginUser", attr);
		model.addAttribute("users", usersRepository.findAll());

		return "users";
	}

	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}
}