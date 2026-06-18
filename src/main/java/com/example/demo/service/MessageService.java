package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Message;
import com.example.demo.repository.MessageRepository;

@Service
public class MessageService {

	private final MessageRepository messageRepository;

	public MessageService(MessageRepository messageRepository) {
		this.messageRepository = messageRepository;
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

	// メッセージ送信
	public void sendMessage(Integer messageId, Integer loginUserId, String content) {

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
	}
}