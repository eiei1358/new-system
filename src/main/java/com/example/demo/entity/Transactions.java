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
 * 取引エンティティ（transactions）。
 * <p>成約後の取引情報。統計の成約数集計・通報詳細（取引トラブル）の表示に利用する。</p>
 * <ul>
 *   <li>{@code status} … 0:成約 / 1:譲渡完了（チーム方針：成約数は status=1 で集計）</li>
 * </ul>
 *
 * @author 管理者統合担当
 */
@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transactions {

	/** 取引ID（主キー） */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "transaction_id")
	private Integer transactionId;

	/** 物品ID（items.item_id） */
	@Column(name = "item_id")
	private Integer itemId;

	/** 出品者ID（users.user_id） */
	@Column(name = "seller_id")
	private Integer sellerId;

	/** 購入者ID（users.user_id） */
	@Column(name = "buyer_id")
	private Integer buyerId;

	/** 状態（0:成約 / 1:譲渡完了） */
	@Column(name = "status")
	private Integer status;

	/** 完了日時 */
	@Column(name = "completed_at")
	private LocalDateTime completedAt;
}
