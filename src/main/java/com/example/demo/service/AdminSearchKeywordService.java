package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.SearchKeywords;
import com.example.demo.repository.SearchKeywordRepository;

/**
 * 検索キー管理サービス（/admin/search-keys）。
 * <p>一覧・登録・編集・削除・有効／無効切り替えを担当する。重複キーワードは登録しない。</p>
 *
 * @author 管理者統合担当
 */
@Service
public class AdminSearchKeywordService {

	/** 状態：有効（0） */
	public static final int STATUS_ACTIVE = 0;
	/** 状態：無効（1） */
	public static final int STATUS_INACTIVE = 1;

	private final SearchKeywordRepository searchKeywordRepository;

	public AdminSearchKeywordService(SearchKeywordRepository searchKeywordRepository) {
		this.searchKeywordRepository = searchKeywordRepository;
	}

	/** 一覧（ID昇順）。 */
	public List<SearchKeywords> findAll() {
		return searchKeywordRepository.findAllByOrderByKeywordIdAsc();
	}

	/** 有効な検索キーのみ。 */
	public List<SearchKeywords> findActive() {
		return searchKeywordRepository.findByStatus(STATUS_ACTIVE);
	}

	/** 1件取得。 */
	public SearchKeywords findById(Integer id) {
		return searchKeywordRepository.findById(id).orElseThrow();
	}

	/**
	 * 登録（初期状態＝有効）。重複キーワードは登録しない。
	 *
	 * @return 登録できた場合 true、重複・空文字で登録しなかった場合 false
	 */
	public boolean create(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			return false;
		}
		String kw = keyword.trim();
		if (searchKeywordRepository.existsByKeyword(kw)) {
			return false;
		}
		SearchKeywords entity = new SearchKeywords();
		entity.setKeyword(kw);
		entity.setStatus(STATUS_ACTIVE);
		entity.setCreatedAt(LocalDateTime.now());
		searchKeywordRepository.save(entity);
		return true;
	}

	/** 編集（キーワード・状態を更新）。 */
	public void update(Integer id, String keyword, Integer status) {
		SearchKeywords entity = findById(id);
		entity.setKeyword(keyword);
		entity.setStatus(status);
		searchKeywordRepository.save(entity);
	}

	/** 削除。 */
	public void delete(Integer id) {
		searchKeywordRepository.deleteById(id);
	}

	/** 有効化。 */
	public void enable(Integer id) {
		SearchKeywords entity = findById(id);
		entity.setStatus(STATUS_ACTIVE);
		searchKeywordRepository.save(entity);
	}

	/** 無効化。 */
	public void disable(Integer id) {
		SearchKeywords entity = findById(id);
		entity.setStatus(STATUS_INACTIVE);
		searchKeywordRepository.save(entity);
	}
}
