package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Message;

public interface MessageRepository extends JpaRepository<Message, Integer> {

	List<Message> findBySenderIdOrReceiverIdOrderByCreatedAtDesc(
			Integer senderId,
			Integer receiverId);

	List<Message> findByItemIdAndSenderIdAndReceiverIdOrItemIdAndSenderIdAndReceiverIdOrderByCreatedAtAsc(
			Integer itemId1,
			Integer senderId1,
			Integer receiverId1,
			Integer itemId2,
			Integer senderId2,
			Integer receiverId2);
}