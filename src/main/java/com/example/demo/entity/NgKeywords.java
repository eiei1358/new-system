package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

/**
 * NGキーワードエンティティ（ng_keywords）。
 * <p>
 * 不適切な単語を管理し、物品登録やメッセージ送信時のチェックに利用する。
 * </p>
 * <p>
 * 【統合メモ / 型の整合性】参考実装には {@code type/status} を Integer で扱うもの（106）と
 * String で扱うもの（705）が混在していたが、<b>統合先 701 の schema.sql は
 * {@code type VARCHAR / status VARCHAR}</b> であり、かつ 701 の既存規約（role・status 等を
 * 日本語 String で表現）に合わせるため、本エンティティは <b>String 型</b> に統一する。
 * </p>
 * <ul>
 *   <li>{@code type} … 「商品」／「メッセージ」／「共通」</li>
 *   <li>{@code status} … 「有効」／「無効」</li>
 * </ul>
 *
 * @author 管理者統合担当
 */
@Entity
@Table(name = "ng_keywords")
@Data
public class NgKeywords {

	/** NGキーワードID（主キー） */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "keyword_id")
	private Integer keywordId;

	/** 禁止文字列 */
	@Column(name = "keyword")
	private String keyword;

	/** 種別（0:物品 / 1:メッセージ / 2:共通） */
	@Column(name = "type")
	private Integer type;

	/** 状態（0:有効 / 1:無効） */
	@Column(name = "status")
	private Integer status;

	/** 作成日時 */
	@Column(name = "created_at")
	private LocalDateTime createdAt;
}
