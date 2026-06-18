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

		System.out.println("入力email = " + email);
		System.out.println("DB password = " + user.getPassword());
		System.out.println("matches = " + passwordEncoder.matches(password, user.getPassword()));

		if (passwordEncoder.matches(password, user.getPassword())) {
			return Optional.of(user);
		}

		return Optional.empty();
	}
}