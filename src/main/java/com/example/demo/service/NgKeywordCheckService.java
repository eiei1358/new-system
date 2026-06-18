package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.NgKeywords;
import com.example.demo.repository.NgKeywordRepository;

/**
 * NGキーワードによるチェック処理サービス。
 * <p>
 * 要件書「13. 管理者による譲渡の監視」に基づき、物品（名称・説明）や
 * メッセージ本文に登録済みのNGキーワード（有効）が含まれるかを判定する。
 * 種別 "共通" は物品・メッセージ双方に適用される。
 * </p>
 * <p>
 * ユーザー側（出品・メッセージ送信）でも、結合後はこのサービスを呼び出して
 * 事前チェックに利用できる（共通利用を想定）。
 * </p>
 *
 * @author 管理者統合担当
 */
@Service
public class NgKeywordCheckService {

	/** 種別：物品（0） */
	public static final int TYPE_ITEM = 0;
	/** 種別：メッセージ（1） */
	public static final int TYPE_MESSAGE = 1;
	/** 種別：共通（2） */
	public static final int TYPE_COMMON = 2;
	/** 状態：有効（0） */
	public static final int STATUS_ACTIVE = 0;

	private final NgKeywordRepository ngKeywordRepository;

	public NgKeywordCheckService(NgKeywordRepository ngKeywordRepository) {
		this.ngKeywordRepository = ngKeywordRepository;
	}

	/**
	 * 物品（名称・説明）に有効なNGキーワード（商品／共通）が含まれるか判定する。
	 */
	public boolean containsNgWordInItem(String name, String description) {
		List<NgKeywords> ngWords = activeWordsFor(TYPE_ITEM);
		return matches(name, ngWords) || matches(description, ngWords);
	}

	/**
	 * メッセージ本文に有効なNGキーワード（メッセージ／共通）が含まれるか判定する。
	 */
	public boolean containsNgWordInMessage(String content) {
		return matches(content, activeWordsFor(TYPE_MESSAGE));
	}

	/**
	 * 物品テキストのNG検証（要件「15. 不適切な利用の防止＝未然防止」）。
	 * <p>NGキーワードを含む場合は {@link IllegalArgumentException} を投げる。
	 * 出品登録の前にユーザー側統合担当が呼び出すための共通入口。</p>
	 */
	public void validateItemText(String name, String description) {
		if (containsNgWordInItem(name, description)) {
			throw new IllegalArgumentException("NGキーワードが含まれているため登録できません。");
		}
	}

	/**
	 * メッセージ本文のNG検証。NGキーワードを含む場合は {@link IllegalArgumentException} を投げる。
	 */
	public void validateMessageText(String content) {
		if (containsNgWordInMessage(content)) {
			throw new IllegalArgumentException("NGキーワードが含まれているため送信できません。");
		}
	}

	/**
	 * 指定種別＋共通の、有効なNGキーワードを取得する。
	 */
	private List<NgKeywords> activeWordsFor(int type) {
		List<NgKeywords> typed = new java.util.ArrayList<>(
				ngKeywordRepository.findByTypeAndStatus(type, STATUS_ACTIVE));
		typed.addAll(ngKeywordRepository.findByTypeAndStatus(TYPE_COMMON, STATUS_ACTIVE));
		return typed;
	}

	private boolean matches(String text, List<NgKeywords> ngWords) {
		if (text == null || text.isBlank()) {
			return false;
		}
		for (NgKeywords ng : ngWords) {
			if (ng.getKeyword() != null && !ng.getKeyword().isBlank()
					&& text.contains(ng.getKeyword())) {
				return true;
			}
		}
		return false;
	}
}
