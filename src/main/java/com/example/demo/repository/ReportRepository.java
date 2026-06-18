package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Report;

/**
 * 通報（reports）リポジトリ。
 *
 * @author 管理者統合担当
 */
@Repository
public interface ReportRepository extends JpaRepository<Report, Integer> {

	/** 全件を新しい順に取得する。 */
	List<Report> findAllByOrderByCreatedAtDesc();

	/** 状態で絞り込み、新しい順に取得する。 */
	List<Report> findByStatusOrderByCreatedAtDesc(Integer status);
}
