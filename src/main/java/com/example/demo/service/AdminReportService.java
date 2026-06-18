package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Report;
import com.example.demo.repository.ReportRepository;

/**
 * 通報確認サービス（/admin/reports）。
 * <p>通報の一覧・絞り込み・詳細・対応状況更新を担当する。</p>
 *
 * @author 管理者統合担当
 */
@Service
public class AdminReportService {

	private final ReportRepository reportRepository;

	public AdminReportService(ReportRepository reportRepository) {
		this.reportRepository = reportRepository;
	}

	/** 全件（新しい順）。 */
	public List<Report> findAll() {
		return reportRepository.findAllByOrderByCreatedAtDesc();
	}

	/** 状態で絞り込み（新しい順）。 */
	public List<Report> findByStatus(Integer status) {
		return reportRepository.findByStatusOrderByCreatedAtDesc(status);
	}

	/** 1件取得。 */
	public Report findById(Integer id) {
		return reportRepository.findById(id).orElseThrow();
	}

	/** 対応状況を更新する（0:未対応 / 1:対応中 / 2:対応済み）。 */
	public void updateStatus(Integer id, Integer status) {
		Report report = findById(id);
		report.setStatus(status);
		reportRepository.save(report);
	}
}
