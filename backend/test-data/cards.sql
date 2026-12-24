-- 開発・動作確認用のテストデータ。
--
-- 流し方（github-demo フォルダで実行する）：
--   docker compose exec db psql -U taskmanagement -f /test-data/cards.sql
--
-- 注意：cards 表のデータを全部消してから入れ直す。手で追加したカードも消える。
-- このファイルは src/main の外にあるので、アプリには含まれない（本番には入らない）。

-- 全件消して、番号（id）も 1 から振り直す
TRUNCATE cards RESTART IDENTITY;

INSERT INTO cards (title, due_date, status, position) VALUES
    -- 未着手（TODO）
    ('牛乳と卵の買い物',             '2026-12-26', 'TODO',        0),
    ('年末の大掃除',                 '2026-12-30', 'TODO',        1),
    ('Spring Boot の入門書を読む',   NULL,         'TODO',        2),
    ('年賀状を書く',                 '2026-12-20', 'TODO',        3),  -- 期日切れ
    ('文房具の買い物（100%オフの券を使う）', NULL, 'TODO',        4),  -- % を含む
    -- 進行中（IN_PROGRESS）
    ('タスク管理アプリの検索 API を作る', '2026-12-28', 'IN_PROGRESS', 0),
    ('spring の設定ファイルを整理する', NULL,       'IN_PROGRESS', 1),
    ('クリスマスの買い物',           '2026-12-24', 'IN_PROGRESS', 2),
    ('部屋の模様替え',               '2026-12-15', 'IN_PROGRESS', 3),  -- 期日切れ
    -- 完了（DONE）
    ('SPRING BOOT の環境づくり',     '2026-12-16', 'DONE',        0),
    ('PostgreSQL を Docker で動かす', '2026-12-22', 'DONE',        1),
    ('日用品の買い物',               NULL,         'DONE',        2);

-- 入ったデータを表示する
SELECT id, title, due_date, status, position FROM cards ORDER BY status, position;
