package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.NgKeywords;

/**
 * NGキーワード（ng_keywords）リポジトリ。
 * <p>
 * NGキーワードの管理（/admin/ngwords）と、物品・メッセージのNGチェック（/admin/monitor）で利用する。
 * 重複防止のため、本プロジェクトの NGキーワードリポジトリは本クラスに一本化する
 * （参考実装の {@code NgKeywordRepository}／{@code NgKeywordsRepository} を集約）。
 * </p>
 *
 * @author 管理者統合担当
 */
@Repository
public interface NgKeywordRepository extends JpaRepository<NgKeywords, Integer> {

	/** 状態（"有効"／"無効"）で取得する。 */
	List<NgKeywords> findByStatus(String status);

	/** 種別＋状態で取得する。 */
	List<NgKeywords> findByTypeAndStatus(String type, String status);

	/** キーワードIDの昇順で全件取得する（一覧表示用）。 */
	List<NgKeywords> findAllByOrderByKeywordIdAsc();
}
