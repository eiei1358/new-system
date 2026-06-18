package com.example.demo.entity;

import java.time.LocalDateTime;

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
 * 検索キーエンティティ（search_keywords）。
 * <p>
 * 管理者が登録・管理する「よく使う検索キー」。物品検索の条件として社員が利用できる。
 * </p>
 * <ul>
 *   <li>{@code status} … 0:有効 / 1:無効</li>
 * </ul>
 *
 * @author 管理者統合担当
 */
@Entity
@Table(name = "search_keywords")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchKeywords {

	/** 検索キーID（主キー） */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "keyword_id")
	private Integer keywordId;

	/** 検索文字列 */
	@Column(name = "keyword")
	private String keyword;

	/** 状態（0:有効 / 1:無効） */
	@Column(name = "status")
	private Integer status;

	/** 作成日時 */
	@Column(name = "created_at")
	private LocalDateTime createdAt;
}
