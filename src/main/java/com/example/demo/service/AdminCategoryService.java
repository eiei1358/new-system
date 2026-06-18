package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Categories;
import com.example.demo.repository.CategoriesRepository;
import com.example.demo.repository.ItemsRepository;

/**
 * カテゴリ管理サービス（/admin/categories）。
 * <p>
 * 既存の {@link Categories} エンティティ／{@link CategoriesRepository}（item-101 担当作成・共有）を
 * そのまま利用し、管理者側の追加・編集・削除を提供する。重複エンティティは作成しない。
 * </p>
 *
 * @author 管理者統合担当
 */
@Service
public class AdminCategoryService {

	private final CategoriesRepository categoriesRepository;
	private final ItemsRepository itemsRepository;

	public AdminCategoryService(CategoriesRepository categoriesRepository,
			ItemsRepository itemsRepository) {
		this.categoriesRepository = categoriesRepository;
		this.itemsRepository = itemsRepository;
	}

	/** 一覧。 */
	public List<Categories> findAll() {
		return categoriesRepository.findAll();
	}

	/** 1件取得。 */
	public Categories findById(Integer id) {
		return categoriesRepository.findById(id).orElseThrow();
	}

	/** 追加。 */
	public void create(String name) {
		Categories c = new Categories();
		c.setName(name);
		categoriesRepository.save(c);
	}

	/** 編集。 */
	public void update(Integer id, String name) {
		Categories c = findById(id);
		c.setName(name);
		categoriesRepository.save(c);
	}

	/**
	 * カテゴリを削除する。
	 * <p>
	 * 物品（items.category_id）から参照されているカテゴリは外部キー制約で削除できないため、
	 * 使用中の場合は削除せず false を返す（関連する物品は<b>絶対に削除しない</b>）。
	 * </p>
	 *
	 * @return 削除した場合 true、使用中で削除しなかった場合 false
	 */
	public boolean deleteCategory(Integer id) {
		if (itemsRepository.existsByCategoryId(id)) {
			return false;
		}
		categoriesRepository.deleteById(id);
		return true;
	}
}
