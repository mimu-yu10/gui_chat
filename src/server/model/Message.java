package server.model;

import java.time.LocalDateTime;

public class Message {
    private String username;
    private String body;
    private LocalDateTime timestamp;

    public Message(String username, String body, LocalDateTime timestamp) {
        this.username = username;
        this.body = body;
        this.timestamp = timestamp;
    }

    public String format() {
        return username + ":" + body;
    }
}
