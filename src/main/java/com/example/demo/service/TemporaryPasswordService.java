package com.example.demo.service;

import java.security.SecureRandom;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 仮パスワードの生成・暗号化を担うサービス。
 * <p>
 * 要件書「3. 社員情報の管理」「4. パスワードの管理」に従い、
 * <b>固定パスワードは使用せず</b>、ランダムな仮パスワードを生成する。
 * 既存（LoginController/AuthController）の生成ロジックと同等のものを共通化したもの。
 * </p>
 *
 * @author 管理者統合担当
 */
@Service
public class TemporaryPasswordService {

	private static final String CHARS =
			"ABCDEFGHIJKLMNOPQRSTUVWXYZ"
			+ "abcdefghijklmnopqrstuvwxyz"
			+ "0123456789";

	private static final int LENGTH = 10;

	private final SecureRandom random = new SecureRandom();

	private final PasswordEncoder passwordEncoder;

	public TemporaryPasswordService(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * ランダムな平文の仮パスワードを生成する（メール通知用）。
	 *
	 * @return 10文字の英数字仮パスワード
	 */
	public String generate() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < LENGTH; i++) {
			sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
		}
		return sb.toString();
	}

	/**
	 * 平文パスワードを暗号化（BCrypt）する。保存はハッシュ値で行う。
	 *
	 * @param raw 平文パスワード
	 * @return ハッシュ化されたパスワード
	 */
	public String encode(String raw) {
		return passwordEncoder.encode(raw);
	}
}
