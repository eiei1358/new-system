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

	/**
	 * 任意キーワードによる物品の曖昧検索（要件「管理者はいつでも曖昧検索できる」）。
	 * <p>キーワードが空の場合は登録済みNGキーワードによる抽出（{@link #findFlaggedItems()}）にフォールバックする。</p>
	 * <p>※ 現状は findAll＋contains 判定。将来 DB 側 LIKE 検索へ置き換えやすいよう本サービス内に閉じる。</p>
	 */
	public List<Items> searchItemsByKeyword(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			return findFlaggedItems();
		}
		String kw = keyword.trim();
		List<Items> result = new ArrayList<>();
		for (Items item : itemsRepository.findAll()) {
			if (contains(item.getName(), kw) || contains(item.getDescription(), kw)) {
				result.add(item);
			}
		}
		return result;
	}

	/**
	 * 任意キーワードによるメッセージの曖昧検索。
	 * <p>キーワードが空の場合は {@link #findFlaggedMessages()} にフォールバックする。</p>
	 */
	public List<Message> searchMessagesByKeyword(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			return findFlaggedMessages();
		}
		String kw = keyword.trim();
		List<Message> result = new ArrayList<>();
		for (Message message : messageRepository.findAll()) {
			if (contains(message.getContent(), kw)) {
				result.add(message);
			}
		}
		return result;
	}

	private boolean contains(String text, String keyword) {
		return text != null && text.contains(keyword);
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
