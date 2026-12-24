package com.example.taskmanagement.card;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

/**
 * カードを検索するときの条件を作る部品。
 *
 * Specification は「WHERE 句の条件1つ分」を表す Spring Data JPA の仕組み。
 * 条件を部品として作っておき、指定された条件だけを AND でつなげて検索できる。
 * （条件の組み合わせごとにメソッドを作らなくてよい）
 */
public final class CardSpecifications {

    /** LIKE の中で特別な意味を持つ記号を、ふつうの文字にするための印。 */
    private static final char ESCAPE = '\\';

    private CardSpecifications() {
    }

    /**
     * 検索条件をまとめて1つにする。
     *
     * @param status  リスト。null なら絞り込まない
     * @param keyword タイトルに含まれる言葉。null や空白だけなら絞り込まない
     */
    public static Specification<Card> search(CardStatus status, String keyword) {
        List<Specification<Card>> conditions = new ArrayList<>();
        if (status != null) {
            conditions.add(hasStatus(status));
        }
        if (keyword != null && !keyword.isBlank()) {
            conditions.add(titleContains(keyword.strip()));
        }
        // allOf：すべての条件を AND でつなぐ。条件が1つもなければ「全件」になる。
        return Specification.allOf(conditions);
    }

    /** WHERE status = ? */
    static Specification<Card> hasStatus(CardStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    /**
     * WHERE lower(title) LIKE lower('%キーワード%') ESCAPE '\'
     *
     * lower で両方を小文字にそろえるので、英字の大文字・小文字を区別しない。
     */
    static Specification<Card> titleContains(String keyword) {
        String pattern = "%" + escapeLike(keyword.toLowerCase()) + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("title")), pattern, ESCAPE);
    }

    /**
     * LIKE では % は「何文字でも」、_ は「どれか1文字」という意味になる。
     * キーワードに含まれるこれらの記号の前に \ を付けて、ふつうの文字として検索させる。
     */
    private static String escapeLike(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c == '%' || c == '_' || c == ESCAPE) {
                sb.append(ESCAPE);
            }
            sb.append(c);
        }
        return sb.toString();
    }
}
