package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 社員（ユーザ）エンティティ。
 * <p>
 * 配布SQL「フリマsql4」（DB: free_market123）準拠。役割・状態は<b>整数コード</b>で保持する。
 * </p>
 * <ul>
 *   <li>{@code role} … 0:社員 / 1:管理者</li>
 *   <li>{@code status} … 0:有効 / 1:無効</li>
 * </ul>
 * <p>
 * 【主キー】{@code user_id} は社員番号をそのまま使う INTEGER（自動採番ではない）。
 * 新規登録時はアプリ側で採番する。
 * </p>
 *
 * @author 管理者統合担当（DB整合: フリマsql4）
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Users {

	/** ユーザID（主キー・社員番号）。自動採番しない。 */
	@Id
	@Column(name = "user_id")
	private Integer user_id;

	/** 氏名 */
	@Column(name = "name")
	private String name;

	/** メールアドレス */
	@Column(name = "email")
	private String email;

	/** パスワード（ハッシュ。配布初期データは平文 'pass'） */
	@Column(name = "password")
	private String password;

	/** 権限（0:社員 / 1:管理者） */
	@Column(name = "role")
	private Integer role;

	/** 部署 */
	@Column(name = "department")
	private String department;

	/** 状態（0:有効 / 1:無効） */
	@Column(name = "status")
	private Integer status;

	/** 作成日時 */
	@Column(name = "created_at")
	private LocalDateTime created_at;

	/** アイコンURL */
	@Column(name = "icon_url")
	private String icon_url;

	/** 最終ログイン日時 */
	@Column(name = "login_at")
	private LocalDateTime login_at;

	/** 仮パスワードかどうか */
	@Column(name = "temporary_password")
	private Boolean temporary_password;

	/** 最後にパスワードを変更した日時 */
	@Column(name = "last_password_change")
	private LocalDateTime last_password_change;

	/** ログイン連続失敗回数（3回以上で status=1 に無効化） */
	@Column(name = "login_fail_count")
	private Integer login_fail_count;

	/**
	 * 管理者判定。
	 *
	 * @return role が 1（管理者）の場合 true
	 */
	public boolean isAdmin() {
		return this.role != null && this.role == 1;
	}
}
