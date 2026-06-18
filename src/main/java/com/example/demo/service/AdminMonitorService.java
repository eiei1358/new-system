package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Items;
import com.example.demo.entity.Message;
import com.example.demo.repository.ItemsRepository;
import com.example.demo.repository.MessageRepository;

/**
 * 不適切コンテンツ監視サービス（/admin/monitor）。
 * <p>
 * 要件書「13. 管理者による譲渡の監視」に基づき、NGキーワードによる曖昧検索で
 * 不適切な物品・メッセージを抽出し、削除を行う。
 * </p>
 * <p>
 * 【重複回避】メッセージは既存の共有エンティティ {@link Message} ／ {@link MessageRepository} を
 * 使用し、参考実装の {@code TradeMessages} ／ {@code TradeMessageRepository} は取り込まない。
 * 物品は既存 {@link Items} ／ {@link ItemsRepository} を使用する。
 * </p>
 *
 * @author 管理者統合担当
 */
@Service
public class AdminMonitorService {

	private final ItemsRepository itemsRepository;
	private final MessageRepository messageRepository;
	private final NgKeywordCheckService ngKeywordCheckService;

	public AdminMonitorService(ItemsRepository itemsRepository,
			MessageRepository messageRepository,
			NgKeywordCheckService ngKeywordCheckService) {
		this.itemsRepository = itemsRepository;
		this.messageRepository = messageRepository;
		this.ngKeywordCheckService = ngKeywordCheckService;
	}

	/** NGキーワードに曖昧一致する物品を抽出する。 */
	public List<Items> findFlaggedItems() {
		List<Items> flagged = new ArrayList<>();
		for (Items item : itemsRepository.findAll()) {
			if (ngKeywordCheckService.containsNgWordInItem(item.getName(), item.getDescription())) {
				flagged.add(item);
			}
		}
		return flagged;
	}

	/** NGキーワードに曖昧一致するメッセージを抽出する。 */
	public List<Message> findFlaggedMessages() {
		List<Message> flagged = new ArrayList<>();
		for (Message message : messageRepository.findAll()) {
			if (ngKeywordCheckService.containsNgWordInMessage(message.getContent())) {
				flagged.add(message);
			}
		}
		return flagged;
	}

	/** 物品1件取得。 */
	public Items findItem(Integer id) {
		return itemsRepository.findById(id).orElseThrow();
	}

	/** メッセージ1件取得。 */
	public Message findMessage(Integer id) {
		return messageRepository.findById(id).orElseThrow();
	}

	/** 不適切な物品を削除する。 */
	public void deleteItem(Integer id) {
		itemsRepository.deleteById(id);
	}

	/** 不適切なメッセージを削除する。 */
	public void deleteMessage(Integer id) {
		messageRepository.deleteById(id);
	}
}
