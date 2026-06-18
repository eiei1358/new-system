package com.example.demo.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 物品エンティティ。
 * <p>
 * 【重要 / 共有コントラクト】本クラスはチーム共有のクラス設計書（items.csv）に基づく定義です。
 * クラス名・プロパティ名・型は1文字も変更してはいけません。既に他メンバーが生成済みの場合は
 * そちらを正とし、本ファイルは重複生成しないでください。
 * </p>
 *
 * @author item-101 担当
 */
@Entity
@Table(name = "items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Items {

    /** 物品ID（主キー） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Integer item_id;

    /** 出品者ID（users.user_id） */
    @Column(name = "user_id")
    private Integer user_id;

    /** 商品名 */
    @Column(name = "name")
    private String name;

    /** 説明 */
    @Column(name = "description")
    private String description;

    /** 商品の状態（0:新品 / 1:新品同様 / 2:中古 / 3:ジャンク） */
    @Column(name = "condition")
    private Integer condition;

    /** 価格 */
    @Column(name = "price")
    private Double price;

    /** 形式（0:無償 / 1:有償 / 2:オークション） */
    @Column(name = "type")
    private Integer type;

    /** 出品状態（0:出品中 / 1:成約 / 2:譲渡完了） */
    @Column(name = "status")
    private Integer status;

    /** カテゴリID（categories.category_id） */
    @Column(name = "category_id")
    private Integer category_id;

    /** 登録期限 */
    @Column(name = "deadline")
    private LocalDate deadline;

    /** 作成日時 */
    @Column(name = "created_at")
    private LocalDateTime created_at;

    /** 受け取り場所（0:神田 / 1:横浜） */
    @Column(name = "place")
    private Integer place;

    /**
     * 期限切れ判定。
     *
     * @return deadline が本日より前の場合 true（期限切れ）、それ以外 false
     */
    public boolean isExpired() {
        return this.deadline != null && this.deadline.isBefore(LocalDate.now());
    }
}
