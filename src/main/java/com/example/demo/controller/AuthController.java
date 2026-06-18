package com.example.demo.controller;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Users;
import com.example.demo.repository.UsersRepository;
import com.example.demo.service.MailService;

@Controller
public class AuthController {

	private final UsersRepository userRepository;
	private final MailService mailService;
	private final PasswordEncoder passwordEncoder;

	public AuthController(
			UsersRepository userRepository,
			MailService mailService,
			PasswordEncoder passwordEncoder) {

		this.userRepository = userRepository;
		this.mailService = mailService;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping("/auth")
	public String menu(Model model) {
		model.addAttribute("users", userRepository.findAll());
		return "users";
	}

	@GetMapping("/auth/users")
	public String users(Model model) {
		model.addAttribute("users", userRepository.findAll());
		return "users";
	}

	@GetMapping("/auth/users/new")
	public String userCreateForm() {
		return "user_create";
	}

	@PostMapping("/auth/users/create")
	public String createUser(
			@RequestParam String name,
			@RequestParam String email,
			@RequestParam String role,
			@RequestParam String department,
			@RequestParam String status,
			Model model) {

		String tempPassword = generateTempPassword();

		Users user = new Users();

		user.setName(name);
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(tempPassword));
		user.setRole(role);
		user.setDepartment(department);
		user.setStatus(status);
		user.setCreated_at(LocalDateTime.now());
		user.setIcon_url(null);
		user.setTemporary_password(true);
		user.setPassword_updated_at(LocalDateTime.now());

		userRepository.save(user);

		mailService.sendTemporaryPasswordMail(
				email,
				name,
				tempPassword);

		model.addAttribute("tempPassword", tempPassword);
		model.addAttribute("users", userRepository.findAll());

		return "users";
	}

	@GetMapping("/auth/users/{id}/edit")
	public String editUser(
			@PathVariable Integer id,
			Model model) {

		Users user = userRepository
				.findById(id)
				.orElseThrow();

		model.addAttribute("user", user);

		return "user_edit";
	}

	@PostMapping("/auth/users/{id}/update")
	public String updateUser(
			@PathVariable Integer id,
			@RequestParam String name,
			@RequestParam String email,
			@RequestParam String password,
			@RequestParam String role,
			@RequestParam String department,
			@RequestParam String status) {

		Users user = userRepository
				.findById(id)
				.orElseThrow();

		user.setName(name);
		user.setEmail(email);

		if (password != null && !password.isBlank()) {
			user.setPassword(passwordEncoder.encode(password));
			user.setTemporary_password(false);
			user.setPassword_updated_at(LocalDateTime.now());
		}

		user.setRole(role);
		user.setDepartment(department);
		user.setStatus(status);

		userRepository.save(user);

		return "redirect:/auth/users";
	}

	@PostMapping("/auth/users/{id}/delete")
	public String deleteUser(
			@PathVariable Integer id) {

		userRepository.deleteById(id);

		return "redirect:/auth/users";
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

	@GetMapping("/auth/categories")
	public String categories() {
		return "category";
	}

	@GetMapping("/auth/search-keys")
	public String searchKeys() {
		return "search";
	}

	@GetMapping("/auth/ng-keywords")
	public String ngKeywords() {
		return "ngword";
	}

	@GetMapping("/auth/items/delete")
	public String deleteItems() {
		return "deitems";
	}

	@GetMapping("/auth/messages/delete")
	public String deleteMessages() {
		return "demessages";
	}

	@GetMapping("/auth/stats")
	public String stats() {
		return "infomation";
	}
}