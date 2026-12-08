# Rose Days

タスクの登録から完了までをブラウザで操作できるJavaの学習用ポートフォリオです。

## スクリーンショット

### PC版

![PC版のタスク一覧](docs/screenshots/desktop.jpg)

### スマートフォン版

<img src="docs/screenshots/mobile.jpg" alt="スマートフォン版のタスク一覧" width="320">

## 学習の出典

侍テラコヤの「Spring Bootの基礎を学ぼう」で取り組んだToDo一覧表示の課題を学習の出発点とし、登録と完了操作を備えた別実装を制作しました。[Spring Boot基礎のToDo課題](https://github.com/aoiiwasa0701-wq/springboot-basic-kadai/tree/main/spring_kadai_todo)

## 実装した機能

- 未完了のタスクを1ページ5件ずつ表示します。
- タスク名、登録日、任意の完了日を入力して登録します。
- チェック操作でタスクを完了にし、完了日を記録して未完了一覧から除外します。
- 完了タブで完了済みのタスクを確認できます。未完了タスクの優先度は期日から自動表示します。当日以前は「高」、翌日から3日以内は「中」、それ以外と期日なしは「通常」です。
- Spring SecurityのログインとフォームのCSRF保護を利用します。

## 使用技術

Java 21、Spring Boot 4.1.2、Spring MVC、Thymeleaf、Spring Security、Spring Data JPA、Hibernate、H2、MariaDB、Lombok、HTML/CSS、Maven Wrapper、JUnit、MockMvc。

## イラスト

ピンクと淡い黄色のバラ、水色のアジサイとブルースター、白いカスミソウ、カフェのコーヒーとノートを描いた水彩風イラストは、OpenAIの画像生成ツールで制作しました。WebPに軽量化し、`src/main/resources/static/art/` に同梱しています。

タスクをカードで表示し、完了時に花びらの演出を表示します。端末でアニメーションを減らす設定が有効な場合は、完了メッセージだけを表示します。

## ローカル起動

Java 21を用意し、プロジェクト直下でWindowsなら `./mvnw.cmd spring-boot:run`、macOS/Linuxなら `./mvnw spring-boot:run` を実行します。ブラウザで `http://localhost:8080/todo/index` を開きます。

既定の `demo` プロファイルはメモリ内H2を利用し、架空のタスクを初期化します。再起動すると初期状態に戻ります。ログイン名は既定で `user` です。パスワードは初回起動時にログへ表示される一時値を使うか、起動前に `SPRING_SECURITY_USER_PASSWORD` を設定してください。

| 環境変数 | 用途 |
| --- | --- |
| `PORT` | HTTPポート。既定は `8080` |
| `SPRING_SECURITY_USER_NAME`、`SPRING_SECURITY_USER_PASSWORD` | ローカルのログイン情報を指定する場合に使用 |
| `SPRING_PROFILES_ACTIVE=mariadb` | MariaDBに接続する場合に指定 |
| `TODO_DB_URL`、`TODO_DB_USER`、`TODO_DB_PASSWORD` | MariaDBプロファイル用。専用DBの接続先と認証情報 |

MariaDBを使用する場合は、専用DBに次のテーブルを用意してください。アプリ起動時のスキーマ変更とサンプルデータ投入は無効です。

```sql
CREATE TABLE todos (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    todo VARCHAR(255),
    register_date DATE,
    complete_date DATE,
    complete_flag BOOLEAN NOT NULL DEFAULT FALSE
);
```

自動テストはWindowsなら `./mvnw.cmd test`、macOS/Linuxなら `./mvnw test` で実行します。未完了一覧への表示、登録、完了、CSRF保護をH2で確認します。

## Renderの公開デモ

Renderでは、リポジトリの `main` をDockerのWeb Serviceとして接続し、インスタンスタイプに **Free** を選びます。Dockerfileのパスは `./Dockerfile`、ヘルスチェックは `/login` です。同じ設定は `render.yaml` にも記載しています。手動で追加する環境変数はありません。ポートはRenderの `PORT` を使います。

Dockerfileは `render` プロファイルで起動し、メモリ内H2と架空の初期タスクを利用します。ログイン画面には起動ごとに生成する公開デモ用の認証情報が表示されます。タスクはデモの利用者間で共有され、再起動すると初期状態に戻ります。架空の内容を入力してください。
