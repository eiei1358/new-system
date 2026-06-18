package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.SearchKeywords;

/**
 * 検索キー（search_keywords）リポジトリ。
 *
 * @author 管理者統合担当
 */
@Repository
public interface SearchKeywordRepository extends JpaRepository<SearchKeywords, Integer> {

	/** 状態（0:有効 / 1:無効）で取得する。 */
	List<SearchKeywords> findByStatus(Integer status);

	/** キーワード完全一致で取得する。 */
	Optional<SearchKeywords> findByKeyword(String keyword);

	/** キーワードの存在確認（重複登録防止用）。 */
	boolean existsByKeyword(String keyword);

	/** キーワードID昇順で全件取得（一覧表示用）。 */
	List<SearchKeywords> findAllByOrderByKeywordIdAsc();
}
