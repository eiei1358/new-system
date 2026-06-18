package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 物品と検索キーの紐付けエンティティ（item_keywords）。
 * <p>
 * 将来のユーザー側出品機能（物品への検索キー付与）統合のために用意する。
 * 現時点では管理画面から直接は使用しない。
 * </p>
 *
 * @author 管理者統合担当
 */
@Entity
@Table(name = "item_keywords")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemKeywords {

	/** ID（主キー） */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;

	/** 物品ID（items.item_id） */
	@Column(name = "item_id")
	private Integer itemId;

	/** 検索キーID（search_keywords.keyword_id） */
	@Column(name = "keyword_id")
	private Integer keywordId;
}
