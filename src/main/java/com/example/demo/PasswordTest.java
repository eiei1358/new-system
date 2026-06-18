package com.example.demo;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {

	public static void main(String[] args) {
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

		String hash = "$2a$10$aoJsW2bApNaplXnFtDDdCe9FgXQRlchyG2ZBsvBNGeD42OyfK.BFq";

		System.out.println(encoder.matches("himitu", hash));
	}
}