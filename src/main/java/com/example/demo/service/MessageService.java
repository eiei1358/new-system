package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Message;
import com.example.demo.entity.Users;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.UsersRepository;

@Service
public class MessageService {

	private static final Logger log = LoggerFactory.getLogger(MessageService.class);

	private final MessageRepository messageRepository;
	private final UsersRepository usersRepository;
	private final NgKeywordCheckService ngKeywordCheckService;
	private final MailService mailService;

	public MessageService(MessageRepository messageRepository,
			UsersRepository usersRepository,
			NgKeywordCheckService ngKeywordCheckService,
			MailService mailService) {
		this.messageRepository = messageRepository;
		this.usersRepository = usersRepository;
		this.ngKeywordCheckService = ngKeywordCheckService;
		this.mailService = mailService;
	}

	// 一覧表示
	public List<Message> findMessageList(Integer loginUserId) {
		return messageRepository
				.findBySenderIdOrReceiverIdOrderByCreatedAtDesc(loginUserId, loginUserId);
	}

	// 個別やり取り表示
	public List<Message> findMessageDetails(Integer messageId, Integer loginUserId) {

		Message baseMessage = messageRepository.findById(messageId)
				.orElseThrow();

		Integer itemId = baseMessage.getItemId();

		Integer partnerId;
		if (baseMessage.getSenderId().equals(loginUserId)) {
			partnerId = baseMessage.getReceiverId();
		} else {
			partnerId = baseMessage.getSenderId();
		}

		return messageRepository
				.findByItemIdAndSenderIdAndReceiverIdOrItemIdAndSenderIdAndReceiverIdOrderByCreatedAtAsc(
						itemId, loginUserId, partnerId,
						itemId, partnerId, loginUserId);
	}

	/**
	 * メッセージ送信。
	 * <p>
	 * 要件に基づき、(1) NGキーワードを含む場合は送信を拒否（保存しない）し
	 * {@link IllegalArgumentException} を投げる。(2) 保存後、受信者へメールでリアルタイム通知する。
	 * メール送信に失敗してもメッセージ保存は成功扱いとする。
	 * </p>
	 */
	public void sendMessage(Integer messageId, Integer loginUserId, String content) {

		// (1) NGキーワードによる未然防止（含む場合は IllegalArgumentException）
		ngKeywordCheckService.validateMessageText(content);

		Message baseMessage = messageRepository.findById(messageId)
				.orElseThrow();

		Integer receiverId;
		if (baseMessage.getSenderId().equals(loginUserId)) {
			receiverId = baseMessage.getReceiverId();
		} else {
			receiverId = baseMessage.getSenderId();
		}

		Message message = new Message();
		message.setSenderId(loginUserId);
		message.setReceiverId(receiverId);
		message.setItemId(baseMessage.getItemId());
		message.setContent(content);
		message.setCreatedAt(LocalDateTime.now());

		messageRepository.save(message);

		// (2) 受信者へのメール通知（失敗してもメッセージ保存は成功扱い）
		notifyReceiver(loginUserId, receiverId, content);
	}

	/** 受信者へメール通知する。送信失敗はログのみ（保存は成功扱い）。 */
	private void notifyReceiver(Integer senderId, Integer receiverId, String content) {
		try {
			Users receiver = usersRepository.findById(receiverId).orElse(null);
			Users sender = usersRepository.findById(senderId).orElse(null);
			if (receiver == null || receiver.getEmail() == null) {
				return;
			}
			String senderName = (sender != null) ? sender.getName() : "送信者";
			mailService.sendMessageNotificationMail(
					receiver.getEmail(), receiver.getName(), senderName, content);
		} catch (MailException e) {
			log.warn("メッセージ通知メールの送信に失敗しました（メッセージ保存は成功）: receiverId={}", receiverId, e);
		}
	}
}
