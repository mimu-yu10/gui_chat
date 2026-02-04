package server.controller;

import server.ChatServer;

import java.io.*;
import java.net.Socket;

// runnableを実装することでスレッドとして動作するように実装している。
public class ClientHandler implements Runnable {
    private Socket socket;
    private ChatServer server;
    private PrintWriter writer;
    private BufferedReader reader;
    private String username;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    // 実際のスレッドの動作を実装
    @Override
    public void run() {
        try {
            // 入出力ストリームを初期化
            writer = new PrintWriter(socket.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // 参加処理（prefixがついているかどうかで参加処理か、送信処理か判断している）
            // 最初の行: "JOIN:ユーザー名"
            String joinMessage = reader.readLine();
            if (joinMessage != null && joinMessage.startsWith("JOIN:")) {
                username = joinMessage.split(":")[1];
                System.out.println(username + " が参加");
                // 最初の入室メッセージを全体に配信
                server.broadcast("SYSTEM:" + username + " が参加しました");
            }

            // メッセージ受信ループ
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("受信: " + line);
                // 各クライアントのスレッドから、全体送信を呼び出す
                server.broadcast(line);

                // DB保存 (username:body 形式からbodyを抽出)
                if (line.contains(":")) {
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2) {
                        server.saveMessage(parts[0], parts[1]);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("通信エラー: " + e.getMessage());
        } finally {
            if (username != null) {
                System.out.println(username + " が退出");
                server.broadcast("SYSTEM:" + username + " が退出しました");
            }
            server.removeClient(this);
            close();
        }
    }

    public void sendMessage(String message) {
        if (writer != null) {
            writer.println(message);
        }
    }

    public String getUsername() {
        return username;
    }

    private void close() {
        try {
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("クローズエラー: " + e.getMessage());
        }
    }
}
