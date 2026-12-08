INSERT INTO todos (todo, register_date, complete_date, complete_flag) VALUES
    ('デモ用資料を作成する', CURRENT_DATE, CURRENT_DATE, FALSE),
    ('サンプル画面を確認する', CURRENT_DATE, DATEADD('DAY', 2, CURRENT_DATE), FALSE),
    ('練習用タスクを完了する', CURRENT_DATE, CURRENT_DATE, TRUE);
