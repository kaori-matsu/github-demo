package com.example.taskmanagement.card;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * カードの処理の決まりごと（ビジネスロジック）を書く層。
 *
 * 役割の分け方（レイヤードアーキテクチャ）：
 *   CardController（受付）    ：リクエストを受け取り、結果を JSON で返すだけ
 *   CardService（店長）       ：どう処理するかの決まりごと。トランザクションもここで決める  ← このクラス
 *   CardRepository（倉庫係）  ：データベースの読み書きだけ
 *
 * Controller は Service だけを呼び、Repository を直接呼ばない。
 * こうしておくと、決まりごとが1か所にまとまり、画面や API の形と関係なくテストできる。
 */
// @Service：このクラスがサービス層の部品であることを Spring に知らせる。
//   Spring が1つだけ作って、必要なところ（CardController）に渡してくれる。
@Service
public class CardService {

    /** 並び順：リスト（status）→ リストの中の順番（position）→ 番号（id）。 */
    static final Sort LIST_ORDER = Sort.by("status", "position", "id");

    private final CardRepository cardRepository;

    public CardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    /**
     * カードを検索する。
     *
     * @param status  リスト。null なら絞り込まない
     * @param keyword タイトルに含まれる言葉。null や空白だけなら絞り込まない
     * @return 条件に合うカード（status → position → id の順）
     */
    // @Transactional(readOnly = true)：読み込みだけのトランザクション。
    //   書き込まないことをデータベースに伝えるので、少しだけ効率がよくなる。
    @Transactional(readOnly = true)
    public List<Card> search(CardStatus status, String keyword) {
        return cardRepository.findAll(CardSpecifications.search(status, keyword), LIST_ORDER);
    }

    /**
     * カードを1枚追加する。新しいカードは、そのリストの一番下に入れる。
     *
     * @param title   タイトル（前後の空白は取り除く）
     * @param dueDate 期日。null なら期日なし
     * @param status  追加するリスト
     * @return 保存したカード（id が振られている）
     */
    // @Transactional：枚数を数える処理と保存する処理を、ひとまとまりで行う。
    //   途中で失敗したら、両方なかったことになる。
    @Transactional
    public Card create(String title, LocalDate dueDate, CardStatus status) {
        // 順番は 0 から数えるので、「今の枚数」が一番下の番号になる。
        int position = (int) cardRepository.countByStatus(status);
        Card card = new Card(title.strip(), dueDate, status, position);
        return cardRepository.save(card);
    }
}
