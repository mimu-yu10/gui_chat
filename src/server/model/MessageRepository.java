package server.model;

import java.sql.*;

public class MessageRepository {
    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    // コンストラクタ
    public MessageRepository() {
        String host = getEnvOrDefault("DB_HOST", "localhost");
        String port = getEnvOrDefault("DB_PORT", "3306");
        String dbName = getEnvOrDefault("DB_NAME", "chat");
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + dbName;
        this.user = getEnvOrDefault("DB_USER", "root");
        this.password = getEnvOrDefault("DB_PASSWORD", "password");
    }

    // 環境変数から読み込むかデフォルトの値を返すヘルパ関数
    private String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value != null) ? value : defaultValue;
    }

    //DB接続
    public void connect() {
        try {
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("DB接続成功: " + url);
        } catch (SQLException e) {
            System.err.println("DB接続失敗: " + e.getMessage());
        }
    }

    // メッセージの永続化
    public void save(String username, String body) {
        if (connection == null) {
            return;
        }

        // 最低限のデータベース設計しかしていないので、そのままInsertする
        // クエリの中の文字列は？で実行してそのプレースホルダに値を入れて実行することで、SQLインジェクションの対策をしている。
        String sql = "INSERT INTO messages (username, body) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, body);
            // クエリ実行
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("メッセージ保存失敗: " + e.getMessage());
        }
    }

    // DB切断
    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("DB切断失敗: " + e.getMessage());
            }
        }
    }
}
