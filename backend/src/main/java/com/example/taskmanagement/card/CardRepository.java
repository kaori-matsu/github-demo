package com.example.taskmanagement.card;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * cards 表を読み書きするための窓口。
 *
 * interface を書くだけで、Spring Data JPA が中身（SQL）を自動で作ってくれる。
 * JpaRepository を継承すると、save（保存）・findById（1件読み込み）・delete（削除）などが最初から使える。
 */
public interface CardRepository extends JpaRepository<Card, Long> {

    /**
     * 全カードを、リスト（status）ごと・リストの中の順番（position）順に並べて読み込む。
     *
     * メソッド名のルール（findAll + OrderBy + 列名 + Asc）から、
     * 「SELECT ... ORDER BY status, position」という SQL が自動で作られる。
     */
    List<Card> findAllByOrderByStatusAscPositionAsc();

    /** 指定したリストにあるカードの枚数を数える（SELECT count(*) ... WHERE status = ?）。 */
    long countByStatus(CardStatus status);
}
