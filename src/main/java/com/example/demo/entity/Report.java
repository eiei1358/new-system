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
 * 通報エンティティ（reports）。
 * <p>
 * 社員が不適切な物品・メッセージ・取引トラブルなどを管理者へ通知した記録。
 * 管理者側は本テーブルを確認・対応する。
 * </p>
 * <ul>
 *   <li>{@code targetType} … 0:物品 / 1:メッセージ / 2:取引トラブル / 3:その他</li>
 *   <li>{@code status} … 0:未対応 / 1:対応中 / 2:対応済み</li>
 * </ul>
 *
 * @author 管理者統合担当
 */
@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Report {

	/** 通報ID（主キー） */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "report_id")
	private Integer reportId;

	/** 対象タイプ（0:物品 / 1:メッセージ / 2:取引トラブル / 3:その他） */
	@Column(name = "target_type")
	private Integer targetType;

	/** 対象ID（item_id / message_id など） */
	@Column(name = "target_id")
	private Integer targetId;

	/** 通報者のユーザID（users.user_id） */
	@Column(name = "user_id")
	private Integer userId;

	/** 通報理由・内容 */
	@Column(name = "reason")
	private String reason;

	/** 状態（0:未対応 / 1:対応中 / 2:対応済み） */
	@Column(name = "status")
	private Integer status;

	/** 作成日時 */
	@Column(name = "created_at")
	private LocalDateTime createdAt;
}
