package com.example.taskmanagement.card;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * cards 表を読み書きするための窓口。
 *
 * interface を書くだけで、Spring Data JPA が中身（SQL）を自動で作ってくれる。
 * JpaRepository を継承すると、save（保存）・findById（1件読み込み）・delete（削除）などが最初から使える。
 * JpaSpecificationExecutor を継承すると、CardSpecifications で作った条件で検索できる
 * （findAll(条件, 並び順)）。
 */
public interface CardRepository extends JpaRepository<Card, Long>, JpaSpecificationExecutor<Card> {

    /** 指定したリストにあるカードの枚数を数える（SELECT count(*) ... WHERE status = ?）。 */
    long countByStatus(CardStatus status);
}
