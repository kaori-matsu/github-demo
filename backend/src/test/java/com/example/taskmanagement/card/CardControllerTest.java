package com.example.taskmanagement.card;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * CardController のテスト。
 *
 * 本物のデータベース（Docker の PostgreSQL）を使うので、
 * 実行する前に github-demo フォルダで docker compose up -d をしておくこと。
 */
// @SpringBootTest：アプリ全体（データベースへの接続も含む）を読み込んでテストする。
// @AutoConfigureMockMvc：MockMvc（にせのリクエストを送る道具）を使えるようにする。
// @Transactional：テストが終わったら、テスト中にデータベースへ書いた内容を取り消す。
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CardRepository cardRepository;

    @Test
    void 追加したカードが一覧で取得できる() throws Exception {
        cardRepository.deleteAll();

        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "買い物", "dueDate": "2026-12-31", "status": "TODO"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("買い物"))
                .andExpect(jsonPath("$.position").value(0));

        // 同じリストに2枚目を追加すると、一番下（position = 1）に入る
        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "掃除", "status": "TODO"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.position").value(1));

        mockMvc.perform(get("/api/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("買い物"))
                .andExpect(jsonPath("$[0].dueDate").value("2026-12-31"))
                .andExpect(jsonPath("$[1].title").value("掃除"))
                .andExpect(jsonPath("$[1].dueDate").value(nullValue()));
    }

    /** 検索のテスト用に、決まったカードを入れておく。 */
    private void 検索用のカードを入れる() {
        cardRepository.deleteAll();
        cardRepository.save(new Card("牛乳の買い物", null, CardStatus.TODO, 0));
        cardRepository.save(new Card("Spring Boot を学ぶ", null, CardStatus.TODO, 1));
        cardRepository.save(new Card("100%オフの券", null, CardStatus.TODO, 2));
        cardRepository.save(new Card("1000円オフの券", null, CardStatus.TODO, 3));
        cardRepository.save(new Card("spring の設定", null, CardStatus.IN_PROGRESS, 0));
        cardRepository.save(new Card("日用品の買い物", null, CardStatus.DONE, 0));
    }

    @Test
    void 条件なしなら全件を返す() throws Exception {
        検索用のカードを入れる();

        mockMvc.perform(get("/api/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6));
    }

    @Test
    void statusで絞り込める() throws Exception {
        検索用のカードを入れる();

        mockMvc.perform(get("/api/cards").param("status", "TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                // リストの中の順番（position）順に並ぶ
                .andExpect(jsonPath("$[0].title").value("牛乳の買い物"))
                .andExpect(jsonPath("$[1].title").value("Spring Boot を学ぶ"))
                .andExpect(jsonPath("$[*].status", everyItem(is("TODO"))));
    }

    @Test
    void キーワードの部分一致で絞り込める() throws Exception {
        検索用のカードを入れる();

        mockMvc.perform(get("/api/cards").param("keyword", "買い物"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title", containsInAnyOrder("牛乳の買い物", "日用品の買い物")));
    }

    @Test
    void キーワードは英字の大文字小文字を区別しない() throws Exception {
        検索用のカードを入れる();

        mockMvc.perform(get("/api/cards").param("keyword", "SPRING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title", containsInAnyOrder("Spring Boot を学ぶ", "spring の設定")));
    }

    @Test
    void キーワードの前後の空白は無視する() throws Exception {
        検索用のカードを入れる();

        mockMvc.perform(get("/api/cards").param("keyword", "  牛乳  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("牛乳の買い物"));

        // 空白だけなら条件なし（全件）
        mockMvc.perform(get("/api/cards").param("keyword", "   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6));
    }

    @Test
    void statusとキーワードを組み合わせられる() throws Exception {
        検索用のカードを入れる();

        mockMvc.perform(get("/api/cards").param("status", "IN_PROGRESS").param("keyword", "spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("spring の設定"));
    }

    @Test
    void 一致するものがなければ空の配列を返す() throws Exception {
        検索用のカードを入れる();

        mockMvc.perform(get("/api/cards").param("keyword", "存在しない言葉"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void キーワードの記号はふつうの文字として扱う() throws Exception {
        検索用のカードを入れる();

        // % が「何文字でも」という意味になると「1000円オフの券」も出てしまう
        mockMvc.perform(get("/api/cards").param("keyword", "0%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("100%オフの券"));

        // _ が「どれか1文字」という意味になると、全件が出てしまう
        mockMvc.perform(get("/api/cards").param("keyword", "_"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void 正しくないstatusなら400を返す() throws Exception {
        mockMvc.perform(get("/api/cards").param("status", "HOGE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void タイトルが空なら400を返す() throws Exception {
        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "  ", "status": "TODO"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void タイトルが51文字なら400を返す() throws Exception {
        String title = "あ".repeat(51);
        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"" + title + "\", \"status\": \"TODO\"}"))
                .andExpect(status().isBadRequest());
    }
}
