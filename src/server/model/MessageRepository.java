package server.model;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageRepository {
    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    public MessageRepository() {
        String host = getEnvOrDefault("DB_HOST", "localhost");
        String port = getEnvOrDefault("DB_PORT", "3306");
        String dbName = getEnvOrDefault("DB_NAME", "chat");
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + dbName;
        this.user = getEnvOrDefault("DB_USER", "root");
        this.password = getEnvOrDefault("DB_PASSWORD", "password");
    }

    private String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value != null) ? value : defaultValue;
    }

    public void connect() {
        try {
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("DB接続成功: " + url);
        } catch (SQLException e) {
            System.err.println("DB接続失敗: " + e.getMessage());
        }
    }

    public void save(String username, String body) {
        if (connection == null) {
            return;
        }

        String sql = "INSERT INTO messages (username, body) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, body);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("メッセージ保存失敗: " + e.getMessage());
        }
    }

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
