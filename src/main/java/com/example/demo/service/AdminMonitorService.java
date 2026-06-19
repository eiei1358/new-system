package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Items;
import com.example.demo.entity.Message;
import com.example.demo.entity.Report;
import com.example.demo.entity.Transactions;
import com.example.demo.repository.ItemsRepository;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.ReportRepository;
import com.example.demo.repository.TransactionRepository;

/**
 * 不適切コンテンツ監視サービス（/admin/monitor）。
 * <p>
 * <b>チーム方針</b>：監視画面は「通報された物品・メッセージ・取引トラブル」を管理者が確認・対応する画面。
 * 表示データは {@code reports} テーブル。NGキーワードによる自動検知一覧ではない。
 * </p>
 *
 * @author 管理者統合担当
 */
@Service
public class AdminMonitorService {

	/** 物品の管理者削除済みステータス（物理削除は行わない）。 */
	public static final int ITEM_STATUS_DELETED = 9;

	private final ReportRepository reportRepository;
	private final ItemsRepository itemsRepository;
	private final MessageRepository messageRepository;
	private final TransactionRepository transactionRepository;

	public AdminMonitorService(ReportRepository reportRepository,
			ItemsRepository itemsRepository,
			MessageRepository messageRepository,
			TransactionRepository transactionRepository) {
		this.reportRepository = reportRepository;
		this.itemsRepository = itemsRepository;
		this.messageRepository = messageRepository;
		this.transactionRepository = transactionRepository;
	}

	/** 通報一覧（新しい順、任意で status 絞り込み）。 */
	public List<Report> findReports(Integer status) {
		if (status != null) {
			return reportRepository.findByStatusOrderByCreatedAtDesc(status);
		}
		return reportRepository.findAllByOrderByCreatedAtDesc();
	}

	/** 通報1件。 */
	public Report findReport(Integer id) {
		return reportRepository.findById(id).orElseThrow();
	}

	/** 通報の対応状況を更新（0:未対応 / 1:対応中 / 2:対応済み）。 */
	public void updateReportStatus(Integer id, Integer status) {
		Report report = findReport(id);
		report.setStatus(status);
		reportRepository.save(report);
	}

	/** 通報対象の物品（target_type=0）。 */
	public Optional<Items> findItem(Integer itemId) {
		return itemsRepository.findById(itemId);
	}

	/** 通報対象のメッセージ（target_type=1）。 */
	public Optional<Message> findMessage(Integer messageId) {
		return messageRepository.findById(messageId);
	}

	/** 通報対象の取引（target_type=2）。 */
	public Optional<Transactions> findTransaction(Integer transactionId) {
		return transactionRepository.findById(transactionId);
	}

	/**
	 * 物品を「管理者削除済み（status=9）」にする（物理削除しない）。
	 * <p>外部キー制約・履歴保全のため {@code deleteById} は使わず、ステータス更新で非表示扱いにする。</p>
	 *
	 * @return 対象が存在し更新できた場合 true
	 */
	public boolean hideItem(Integer itemId) {
		return itemsRepository.findById(itemId).map(item -> {
			item.setStatus(ITEM_STATUS_DELETED);
			itemsRepository.save(item);
			return true;
		}).orElse(false);
	}
}
