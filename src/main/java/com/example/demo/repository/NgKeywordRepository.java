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

	/** 状態（0:有効 / 1:無効）で取得する。 */
	List<NgKeywords> findByStatus(Integer status);

	/** 種別（0物品/1メッセージ/2共通）＋状態（0有効/1無効）で取得する。 */
	List<NgKeywords> findByTypeAndStatus(Integer type, Integer status);

	/** キーワードIDの昇順で全件取得する（一覧表示用）。 */
	List<NgKeywords> findAllByOrderByKeywordIdAsc();
}
