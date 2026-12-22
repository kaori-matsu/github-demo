package com.example.taskmanagement.card;

/**
 * カードがどのリストにあるか。
 *
 * enum は「決まった値の中から1つを選ぶ」ための Java の書き方。
 * データベースには "TODO" のような文字列で保存する（Card の @Enumerated を参照）。
 */
public enum CardStatus {
    /** 未着手 */
    TODO,
    /** 進行中 */
    IN_PROGRESS,
    /** 完了 */
    DONE
}
