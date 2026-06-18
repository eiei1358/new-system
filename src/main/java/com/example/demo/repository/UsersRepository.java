package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Users;

/**
 * 社員（users）リポジトリ。
 * <p>
 * ログイン認証（メールアドレス＋パスワード照合）に利用する。
 * エンティティはクラス設計書（CSV）準拠の {@link Users}（複数形・snake_case）。
 * </p>
 * <p>
 * 【統合メモ】ログイン担当が作成していた {@code com.example.demo.Repository.UserRepository}
 * （{@code User} 単数・camelCase）は、契約（CSV）の {@code Users} に統一するため本リポジトリへ集約した。
 * </p>
 *
 * @author 統合担当
 */
@Repository
public interface UsersRepository extends JpaRepository<Users, Integer> {
	Optional<Users> findByEmail(String email);

	Optional<Users> findByEmailAndPassword(String email, String password);

	/**
	 * 現在の最大 user_id（社員番号）を取得する。新規社員の採番に使用する。
	 * 1件も無い場合は 26000 を返し、+1 して 26001 から採番できるようにする。
	 */
	@Query("SELECT COALESCE(MAX(u.user_id), 26000) FROM Users u")
	Integer findMaxUserId();
}
