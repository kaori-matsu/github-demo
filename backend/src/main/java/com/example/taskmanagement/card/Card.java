package com.example.taskmanagement.card;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * カード1枚分のデータ。
 *
 * データベースの cards 表の1行と、このクラスの1つのオブジェクトが対応する。
 * 表は Flyway（db/migration/V1__create_cards.sql）で作り、
 * JPA は起動時に、このクラスと表の形が合っているかを確かめる（ddl-auto=validate）。
 */
// @Entity：このクラスがデータベースの表に対応することを JPA に知らせる。
@Entity
// @Table：対応する表の名前。
@Table(name = "cards")
public class Card {

    // @Id：この列が「行を区別する番号（主キー）」であること。
    // @GeneratedValue(IDENTITY)：番号はデータベースが自動で振る（BIGSERIAL）。
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String title;

    // Java の名前 dueDate は、表では自動で due_date という列名になる。
    private LocalDate dueDate;

    // @Enumerated(STRING)：enum を "TODO" のような文字列で保存する。
    //   （指定しないと 0, 1, 2 の番号で保存され、enum の順番を変えると壊れる）
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardStatus status;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /** JPA がデータベースから読み込むときに使う、引数のないコンストラクター。 */
    protected Card() {
    }

    public Card(String title, LocalDate dueDate, CardStatus status, int position) {
        this.title = title;
        this.dueDate = dueDate;
        this.status = status;
        this.position = position;
    }

    // @PrePersist：初めて保存する直前に呼ばれる。作成日時と更新日時を入れる。
    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    // @PreUpdate：変更を保存する直前に呼ばれる。更新日時を新しくする。
    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public CardStatus getStatus() {
        return status;
    }

    public int getPosition() {
        return position;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
