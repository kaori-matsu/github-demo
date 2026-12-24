package com.example.taskmanagement.card;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.jpa.domain.Specification;

/**
 * CardService のテスト。
 *
 * CardRepository を「にせもの」（モック）に差し替えて、CardService の決まりごとだけを確かめる。
 * データベースも Spring も使わないので、速く動く（docker compose up をしていなくても通る）。
 */
class CardServiceTest {

    private CardRepository cardRepository;
    private CardService cardService;

    // @BeforeEach：それぞれのテストの前に呼ばれる。毎回新しいにせものを用意する。
    @BeforeEach
    void setUp() {
        // Mockito.mock：中身のない CardRepository を作る。
        //   when(...).thenReturn(...) で「こう呼ばれたら、これを返す」と決められる。
        cardRepository = Mockito.mock(CardRepository.class);
        cardService = new CardService(cardRepository);
        // save は、受け取ったカードをそのまま返すことにする
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void 新しいカードはリストの一番下に入る() {
        // 未着手のリストに、もう3枚あることにする
        when(cardRepository.countByStatus(CardStatus.TODO)).thenReturn(3L);

        Card card = cardService.create("買い物", LocalDate.of(2026, 12, 31), CardStatus.TODO);

        // 順番は 0 から数えるので、4枚目は position = 3
        assertThat(card.getPosition()).isEqualTo(3);
        assertThat(card.getStatus()).isEqualTo(CardStatus.TODO);
        assertThat(card.getDueDate()).isEqualTo(LocalDate.of(2026, 12, 31));
        verify(cardRepository).save(card);
    }

    @Test
    void 空のリストに追加すると順番は0になる() {
        when(cardRepository.countByStatus(CardStatus.DONE)).thenReturn(0L);

        Card card = cardService.create("掃除", null, CardStatus.DONE);

        assertThat(card.getPosition()).isZero();
        assertThat(card.getDueDate()).isNull();
    }

    @Test
    void タイトルの前後の空白は取り除く() {
        Card card = cardService.create("  買い物  ", null, CardStatus.TODO);

        assertThat(card.getTitle()).isEqualTo("買い物");
    }

    @Test
    void 枚数は追加するリストだけで数える() {
        cardService.create("買い物", null, CardStatus.IN_PROGRESS);

        verify(cardRepository).countByStatus(CardStatus.IN_PROGRESS);
        verify(cardRepository, never()).countByStatus(CardStatus.TODO);
        verify(cardRepository, never()).countByStatus(CardStatus.DONE);
    }

    @Test
    @SuppressWarnings("unchecked")
    void 検索は決まった並び順でリポジトリに頼む() {
        Card card = new Card("買い物", null, CardStatus.TODO, 0);
        when(cardRepository.findAll(any(Specification.class), eq(CardService.LIST_ORDER)))
                .thenReturn(List.of(card));

        List<Card> result = cardService.search(CardStatus.TODO, "買い物");

        assertThat(result).containsExactly(card);
        verify(cardRepository).findAll(any(Specification.class), eq(CardService.LIST_ORDER));
    }
}
