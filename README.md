# ソフトウェア開発課題B

## 言語・ランタイム

- Java (JDK 17 / eclipse-temurin)

## アプリケーション構成

| レイヤー | 技術 | 用途 |
|---|---|---|
| GUI | Swing | クライアントUI |
| 通信 | java.net.Socket / ServerSocket | TCP/IPソケット、テキストベースプロトコル |
| 並行処理 | java.lang.Thread | Clientごとにスレッドを生成、クライアント側でUIとサーバー通信の分離 |
| 永続化 | JDBC + MySQL 8.0 | メッセージの保存 |

## インフラ・ビルド

| 技術 | 用途 |
|---|---|
| Docker + Docker Compose 3.8 | サーバーとMySQLのコンテナ化 |
| Makefile + javac | ビルド自動化 |
| mysql-connector-j 8.0.33 | Dockerfile内で取得 |

## アーキテクチャ

- MVCパターン — View: `ChatFrame`, Controller: `ClientHandler`/`ChatClient`, Model: `Message`/`MessageRepository`
- プロトコル — 改行区切りのテキスト形式（`JOIN:ユーザー名`, `ユーザー名:本文`, `SYSTEM:通知`）

## 開発環境

- IntelliJ IDEA（`.idea/`, `.iml`）
- VScode（`./metals`）

## 特徴

- クライアントはローカル実行、サーバー+DBはDockerコンテナで動作する分離構成
- Dockerによる個人の環境差分を回避
- 工夫した特徴の詳細はレポートを参照してほしい。
