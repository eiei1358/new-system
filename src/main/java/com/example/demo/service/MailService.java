package com.example.demo.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

	private final JavaMailSender mailSender;

	public MailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	public void sendTemporaryPasswordMail(String to, String name, String tempPassword) {
		SimpleMailMessage message = new SimpleMailMessage();

		message.setTo(to);
		message.setSubject("【社内フリマ】仮パスワードのお知らせ");
		message.setText(
				name + " 様\n\n" +
						"社内フリマシステムのアカウントが作成されました。\n\n" +
						"仮パスワード：" + tempPassword + "\n\n" +
						"初回ログイン後、パスワード変更を行ってください。");

		mailSender.send(message);
	}
}