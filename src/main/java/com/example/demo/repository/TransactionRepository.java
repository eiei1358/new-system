package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Transactions;

/**
 * 取引（transactions）リポジトリ。
 * <p>統計の成約数集計（status=1）と通報詳細での取引情報表示に利用する。</p>
 *
 * @author 管理者統合担当
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transactions, Integer> {

	/** 指定ステータスの件数（成約数＝status=1）。 */
	long countByStatus(Integer status);
}
