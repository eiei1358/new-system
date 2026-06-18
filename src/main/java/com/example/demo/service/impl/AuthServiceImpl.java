package com.example.demo.service.impl;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Users;
import com.example.demo.repository.UsersRepository;
import com.example.demo.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {

	private final UsersRepository usersRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthServiceImpl(UsersRepository usersRepository,
			PasswordEncoder passwordEncoder) {
		this.usersRepository = usersRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public Optional<Users> authenticate(String email, String password) {

		Optional<Users> userOpt = usersRepository.findByEmail(email);

		if (userOpt.isEmpty()) {
			return Optional.empty();
		}

		Users user = userOpt.get();

		if (passwordMatches(password, user.getPassword())) {
			return Optional.of(user);
		}

		return Optional.empty();
	}

	/**
	 * パスワード照合。
	 * <p>
	 * 配布初期データ（フリマsql4）は password 列が {@code CHAR(64)} で平文 'pass' が
	 * 空白パディングされて格納されるため、前後の空白を除去して照合する。<br>
	 * 値が BCrypt ハッシュ（{@code $2...}）の場合は {@link PasswordEncoder#matches} を、
	 * それ以外（平文）の場合は単純比較を行う。
	 * </p>
	 * <p>※ 本番運用では平文保存は禁止。配布データでの動作確認用の互換措置（TODO: ハッシュ化）。</p>
	 */
	private boolean passwordMatches(String rawPassword, String stored) {
		if (rawPassword == null || stored == null) {
			return false;
		}
		String s = stored.trim();
		if (s.startsWith("$2")) {
			return passwordEncoder.matches(rawPassword, s);
		}
		return s.equals(rawPassword);
	}
}