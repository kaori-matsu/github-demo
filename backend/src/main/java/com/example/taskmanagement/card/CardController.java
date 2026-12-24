package com.example.taskmanagement.card;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * カードの API。
 *
 * GET  /api/cards ：カードを返す（status・keyword で絞り込める）
 * POST /api/cards ：カードを1枚追加する
 *
 * このクラスは「受付」の役。リクエストを受け取って入力をチェックし、
 * 処理は CardService に任せ、結果を返す JSON の形に詰め直すだけにする。
 * （データベースを直接さわらない）
 */
@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    // コンストラクターの引数に書くと、Spring が CardService を用意して渡してくれる（依存性の注入）。
    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    /**
     * カードを追加するときに受け取る JSON の形。
     *
     * 例：{"title": "買い物", "dueDate": "2026-12-31", "status": "TODO"}
     * 入力チェックの注釈を付けておくと、@Valid の付いた引数で自動でチェックされ、
     * 合わないときは 400（Bad Request）が返る。
     */
    public record CreateCardRequest(
            // 空や空白だけはだめ・50文字まで（要件定義書 F-2）
            @NotBlank @Size(max = 50) String title,
            // 期日は省略してよい（要件定義書 F-6）
            LocalDate dueDate,
            // どのリストに追加するか（TODO / IN_PROGRESS / DONE）
            @NotNull CardStatus status) {
    }

    /**
     * 返す JSON の形。
     *
     * Card（データベースの1行）をそのまま返さず、画面に必要な項目だけを詰め直す。
     * こうしておくと、表の列を変えても API の形が勝手に変わらない。
     */
    public record CardResponse(Long id, String title, LocalDate dueDate, CardStatus status, int position) {
        static CardResponse from(Card card) {
            return new CardResponse(card.getId(), card.getTitle(), card.getDueDate(),
                    card.getStatus(), card.getPosition());
        }
    }

    /**
     * カードを検索する。条件はどちらも省略でき、両方指定すると AND（両方に合うもの）になる。
     *
     * 例：/api/cards                          全件
     *     /api/cards?status=TODO              未着手のカードだけ
     *     /api/cards?keyword=買い物            タイトルに「買い物」を含むカード
     *     /api/cards?status=DONE&keyword=spring 両方に合うカード
     */
    // @RequestParam：URL の ?status=... や &keyword=... の値を受け取る。
    //   required = false なので、付けなくてもよい（そのときは null が入る）。
    //   status に TODO / IN_PROGRESS / DONE 以外が来たら、Spring が自動で 400 を返す。
    @GetMapping
    public List<CardResponse> list(
            @RequestParam(required = false) CardStatus status,
            @RequestParam(required = false) String keyword) {
        return cardService.search(status, keyword).stream()
                .map(CardResponse::from)
                .toList();
    }

    // @ResponseStatus(CREATED)：成功したときに 200 ではなく 201（作成した）を返す。
    // @RequestBody：送られてきた JSON を CreateCardRequest に変換して受け取る。
    //   順番の決め方などの決まりごとは CardService.create に書いてある。
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponse create(@Valid @RequestBody CreateCardRequest request) {
        Card card = cardService.create(request.title(), request.dueDate(), request.status());
        return CardResponse.from(card);
    }
}
