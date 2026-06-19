package com.example.demo.service.impl;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

import com.example.demo.dto.CategoryStat;
import com.example.demo.dto.StatisticsResult;
import com.example.demo.dto.TimeSeriesPoint;
import com.example.demo.entity.Categories;
import com.example.demo.entity.Items;
import com.example.demo.form.StatisticsSearchForm;
import com.example.demo.repository.CategoriesRepository;
import com.example.demo.repository.ItemsRepository;
import com.example.demo.repository.TransactionRepository;
import com.example.demo.service.StatisticsService;

/**
 * {@link StatisticsService} の DB集計実装。
 * <p>
 * チーム方針に合わせ、Java側で集計する（日付フォーマットの不具合を避けるため）。
 * </p>
 * <ul>
 *   <li>総出品数：{@code items} 件数</li>
 *   <li>成約数：{@code transactions.status = 1} の件数</li>
 *   <li>カテゴリ別出品数：{@code items.category_id} ごとの件数</li>
 *   <li>日別／月別出品数：{@code items.created_at} を日（yyyy-MM-dd）／月（yyyy-MM）で集計</li>
 * </ul>
 *
 * @author 管理者統合担当
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

	private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	private final ItemsRepository itemsRepository;
	private final CategoriesRepository categoriesRepository;
	private final TransactionRepository transactionRepository;

	public StatisticsServiceImpl(ItemsRepository itemsRepository,
			CategoriesRepository categoriesRepository,
			TransactionRepository transactionRepository) {
		this.itemsRepository = itemsRepository;
		this.categoriesRepository = categoriesRepository;
		this.transactionRepository = transactionRepository;
	}

	@Override
	public StatisticsResult getStatistics(StatisticsSearchForm form) {

		boolean monthly = "monthly".equals(form.getPeriod());

		List<Items> items = itemsRepository.findAll();

		StatisticsResult result = new StatisticsResult();

		// --- 総出品数・成約数・成約率 ---
		long listingCount = items.size();
		long dealCount = transactionRepository.countByStatus(1); // 成約数＝status=1
		result.setListingCount(listingCount);
		result.setDealCount(dealCount);
		result.setDealRate(listingCount == 0 ? 0.0
				: Math.round((double) dealCount / listingCount * 1000.0) / 10.0);

		// --- カテゴリ別出品数 ---
		Map<Integer, String> categoryNames = new LinkedHashMap<>();
		for (Categories c : categoriesRepository.findAll()) {
			categoryNames.put(c.getCategory_id(), c.getName());
		}
		Map<Integer, Long> byCategory = new LinkedHashMap<>();
		categoryNames.keySet().forEach(id -> byCategory.put(id, 0L));
		for (Items item : items) {
			byCategory.merge(item.getCategory_id(), 1L, Long::sum);
		}
		List<CategoryStat> categoryStats = new ArrayList<>();
		byCategory.forEach((id, cnt) ->
				categoryStats.add(new CategoryStat(
						categoryNames.getOrDefault(id, "未分類(" + id + ")"), cnt, 0L)));
		result.setCategoryStats(categoryStats);

		// --- 日別／月別 出品数（時系列） ---
		Map<String, Long> bucket = new TreeMap<>(); // ラベル昇順
		for (Items item : items) {
			if (item.getCreated_at() == null) {
				continue;
			}
			String label = monthly
					? YearMonth.from(item.getCreated_at()).toString()       // yyyy-MM
					: item.getCreated_at().toLocalDate().format(DAY_FMT);   // yyyy-MM-dd
			bucket.merge(label, 1L, Long::sum);
		}
		List<TimeSeriesPoint> timeSeries = new ArrayList<>();
		bucket.forEach((label, cnt) -> timeSeries.add(new TimeSeriesPoint(label, cnt)));
		result.setTimeSeries(timeSeries);

		result.setHasData(listingCount > 0 || dealCount > 0);
		return result;
	}
}
