package com.example.taskmanagement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * HelloController のテスト。
 *
 * 本当にサーバーを起動しなくても、MockMvc（にせのリクエストを送る道具）で
 * API の動きを確かめられる。
 */
// @WebMvcTest：指定したコントローラーだけを読み込んでテストする（アプリ全体より速い）。
@WebMvcTest(HelloController.class)
class HelloControllerTest {

    // @Autowired：Spring が用意した MockMvc を、この変数に入れてもらう。
    @Autowired
    private MockMvc mockMvc;

    @Test
    void helloはメッセージをJSONで返す() throws Exception {
        mockMvc.perform(get("/api/hello"))
                // HTTP のステータスが 200（成功）であること
                .andExpect(status().isOk())
                // JSON の "message" の値が期待どおりであること
                .andExpect(jsonPath("$.message").value("Hello, Spring Boot!"));
    }
}
