package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.NgKeywords;
import com.example.demo.repository.NgKeywordRepository;

/**
 * NGキーワード管理サービス（/admin/ngwords）。
 * <p>一覧・登録・編集・削除・有効／無効切り替えを担当する。</p>
 *
 * @author 管理者統合担当
 */
@Service
public class AdminNgKeywordService {

	/** 状態：有効（0） */
	public static final int STATUS_ACTIVE = 0;
	/** 状態：無効（1） */
	public static final int STATUS_INACTIVE = 1;

	private final NgKeywordRepository ngKeywordRepository;

	public AdminNgKeywordService(NgKeywordRepository ngKeywordRepository) {
		this.ngKeywordRepository = ngKeywordRepository;
	}

	/** 一覧（ID昇順）。 */
	public List<NgKeywords> findAll() {
		return ngKeywordRepository.findAllByOrderByKeywordIdAsc();
	}

	/** 1件取得。 */
	public NgKeywords findById(Integer id) {
		return ngKeywordRepository.findById(id).orElseThrow();
	}

	/** 登録（初期状態＝有効）。type は 0物品/1メッセージ/2共通。 */
	public void create(String keyword, Integer type) {
		NgKeywords kw = new NgKeywords();
		kw.setKeyword(keyword);
		kw.setType(type);
		kw.setStatus(STATUS_ACTIVE);
		kw.setCreatedAt(LocalDateTime.now());
		ngKeywordRepository.save(kw);
	}

	/** 編集（キーワード・種別を更新）。 */
	public void update(Integer id, String keyword, Integer type) {
		NgKeywords kw = findById(id);
		kw.setKeyword(keyword);
		kw.setType(type);
		ngKeywordRepository.save(kw);
	}

	/** 削除。 */
	public void delete(Integer id) {
		ngKeywordRepository.deleteById(id);
	}

	/** 有効化。 */
	public void enable(Integer id) {
		NgKeywords kw = findById(id);
		kw.setStatus(STATUS_ACTIVE);
		ngKeywordRepository.save(kw);
	}

	/** 無効化。 */
	public void disable(Integer id) {
		NgKeywords kw = findById(id);
		kw.setStatus(STATUS_INACTIVE);
		ngKeywordRepository.save(kw);
	}
}
