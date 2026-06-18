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

	/**
	 * メッセージ受信者へのリアルタイム通知メール（要件「8. 譲渡に関するメッセージのやりとり」）。
	 *
	 * @param to           受信者メールアドレス
	 * @param receiverName 受信者氏名
	 * @param senderName   送信者氏名
	 * @param content      メッセージ本文
	 */
	public void sendMessageNotificationMail(String to, String receiverName,
			String senderName, String content) {
		SimpleMailMessage message = new SimpleMailMessage();

		message.setTo(to);
		message.setSubject("【社内フリマ】新着メッセージのお知らせ");
		message.setText(
				receiverName + " 様\n\n" +
						senderName + " さんからメッセージが届きました。\n\n" +
						"――――――――――――――――――\n" +
						content + "\n" +
						"――――――――――――――――――\n\n" +
						"システムにログインしてご確認ください。");

		mailSender.send(message);
	}
}