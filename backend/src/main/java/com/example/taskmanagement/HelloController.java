package com.example.taskmanagement;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 動作確認用のコントローラー。
 *
 * Spring Boot が起動して、ブラウザからのリクエストに応答できるかを確かめるためのもの。
 * ブラウザで http://localhost:8080/api/hello を開くと、JSON が表示される。
 */
// @RestController：このクラスが「Web の API」であることを Spring に知らせる。
//   メソッドの戻り値は、画面（HTML）ではなく、JSON に変換されてそのまま返される。
@RestController
// @RequestMapping：このクラスのすべての API の URL の先頭に "/api" を付ける。
//   後で React から呼ぶ API も、すべて /api から始める予定。
@RequestMapping("/api")
public class HelloController {

    /**
     * 返す JSON の形。
     *
     * record は「値を入れておくだけのクラス」を短く書くための Java の書き方。
     * Spring Boot が自動で {"message": "..."} という JSON に変換してくれる。
     */
    public record HelloResponse(String message) {
    }

    // @GetMapping：GET リクエスト（ブラウザで URL を開いたときなど）で
    //   "/api" + "/hello" = "/api/hello" にアクセスされたら、このメソッドを呼ぶ。
    @GetMapping("/hello")
    public HelloResponse hello() {
        return new HelloResponse("Hello, Spring Boot!");
    }
}
