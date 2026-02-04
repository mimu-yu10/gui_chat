package server;

import server.controller.ClientHandler;
import server.model.MessageRepository;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ChatServer {
    private static final int PORT = 12345;

    private ServerSocket serverSocket;
    private List<ClientHandler> clients;
    private MessageRepository repository;

    // コンストラクタ
    public ChatServer() {
        clients = new ArrayList<>();
        repository = new MessageRepository();
    }

    // サーバー起動
    public void start() {
        repository.connect();

        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("サーバ起動: ポート " + PORT + " で待機中");

            while (true) {
                // ここでクライアントを受付（ブロッキング処理）
                Socket socket = serverSocket.accept();
                System.out.println("クライアント接続");

                ClientHandler handler = new ClientHandler(socket, this);
                clients.add(handler);
                // クライアントごとにスレッドを生成
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("サーバエラー: " + e.getMessage());
        } finally {
            repository.close();
        }
    }

    // クライアントのスレッドから呼び出されて、全体のクライアントへ送信
    public synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    public synchronized void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    public void saveMessage(String username, String body) {
        // リポジトリの保存メソッドを呼び出し
        repository.save(username, body);
    }
}
