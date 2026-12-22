-- カードの表を作る。
-- Flyway は、このファイル名の V1 のような番号の順に SQL を1回だけ実行し、
-- 実行した記録を flyway_schema_history という表に残す。
-- 一度実行したファイルは書き換えず、変更は V2__... のような新しいファイルで行う。
CREATE TABLE cards (
    -- カードの番号。BIGSERIAL は追加するたびに自動で 1, 2, 3... と振られる
    id         BIGSERIAL    PRIMARY KEY,
    -- タイトル（必須・50文字まで。要件定義書 F-2）
    title      VARCHAR(50)  NOT NULL,
    -- 期日（設定しなくてもよい。要件定義書 F-6）
    due_date   DATE,
    -- どのリストにあるか（未着手・進行中・完了）
    status     VARCHAR(20)  NOT NULL CHECK (status IN ('TODO', 'IN_PROGRESS', 'DONE')),
    -- リストの中での順番（0 から。技術選定書 6章）
    position   INTEGER      NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at TIMESTAMP    NOT NULL DEFAULT now()
);
