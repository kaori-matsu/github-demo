package com.example.taskmanagement.card;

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
