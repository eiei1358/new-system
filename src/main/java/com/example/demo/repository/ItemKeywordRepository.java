package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.ItemKeywords;

/**
 * 物品-検索キー紐付け（item_keywords）リポジトリ。
 * <p>将来のユーザー側出品機能統合のために用意する。</p>
 *
 * @author 管理者統合担当
 */
@Repository
public interface ItemKeywordRepository extends JpaRepository<ItemKeywords, Integer> {

	/** 物品IDで紐付けを取得する。 */
	List<ItemKeywords> findByItemId(Integer itemId);

	/** 検索キーIDで紐付けを取得する。 */
	List<ItemKeywords> findByKeywordId(Integer keywordId);
}
