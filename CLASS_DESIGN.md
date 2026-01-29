# クラス設計書

本ドキュメントでは、リアルタイムチャットアプリケーションのクラス設計を記述する。

---

## 1. 全体構成

```
chat-app/
├── src/
│   ├── client/                 # クライアント側 (3クラス)
│   │   ├── ClientMain.java
│   │   ├── ChatFrame.java
│   │   └── ChatClient.java
│   │
│   └── server/                 # サーバ側 (MVC)
│       ├── controller/
│       │   └── ClientHandler.java
│       ├── model/
│       │   ├── Message.java
│       │   └── MessageRepository.java
│       ├── ChatServer.java
│       └── ServerMain.java
│
├── docker-compose.yml
└── init.sql
```

---

## 2. クライアント側クラス

### 2.1 ClientMain

**役割：** エントリーポイント

```java
public class ClientMain {
    public static void main(String[] args) {
        // ユーザー名入力
        String username = JOptionPane.showInputDialog("ユーザー名を入力");

        // ChatFrame起動
        new ChatFrame(username);
    }
}
```

---

### 2.2 ChatFrame

**役割：** GUI画面 + イベント処理

```java
public class ChatFrame extends JFrame {
    private JTextArea messageArea;
    private JTextField inputField;
    private JButton sendButton;
    private ChatClient client;
    private String username;

    // コンストラクタ
    public ChatFrame(String username) {
        this.username = username;
        // GUI初期化
        // ChatClient生成・接続
        // イベント設定
    }

    // メッセージ一覧に追加
    public void appendMessage(String message) {
        messageArea.append(message + "\n");
    }

    // 送信ボタン押下時
    private void sendMessage() {
        String text = inputField.getText();
        if (!text.isEmpty()) {
            client.send(username + ":" + text);
            inputField.setText("");
        }
    }
}
```

**画面構成：**
- BorderLayout を使用
- CENTER: JScrollPane(JTextArea) - メッセージ一覧
- SOUTH: JPanel(JTextField + JButton) - 入力エリア

---

### 2.3 ChatClient

**役割：** サーバとのSocket通信

```java
public class ChatClient {
    private static final String HOST = "localhost";
    private static final int PORT = 12345;

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;
    private ChatFrame frame;  // 画面への参照

    // コンストラクタ
    public ChatClient(ChatFrame frame) {
        this.frame = frame;
    }

    // サーバに接続
    public void connect(String username) throws IOException {
        socket = new Socket(HOST, PORT);
        writer = new PrintWriter(socket.getOutputStream(), true);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // 参加メッセージ送信
        writer.println("JOIN:" + username);

        // 受信スレッド開始
        startReceiving();
    }

    // メッセージ送信
    public void send(String message) {
        writer.println(message);
    }

    // 受信スレッド
    private void startReceiving() {
        new Thread(() -> {
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    String msg = line;
                    SwingUtilities.invokeLater(() -> frame.appendMessage(msg));
                }
            } catch (IOException e) {
                // 切断
            }
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(frame, "切断されました");
                System.exit(0);
            });
        }).start();
    }
}
```

---

## 3. サーバ側クラス

### 3.1 ServerMain

**役割：** サーバアプリケーションのエントリーポイント

```java
public class ServerMain {
    public static void main(String[] args)
}
```

- ChatServer を生成して起動

---

### 3.2 ChatServer

**役割：** クライアント接続の受付と管理

```java
public class ChatServer {
    private static final int PORT = 12345;

    private ServerSocket serverSocket;
    private ExecutorService executor;
    private List<ClientHandler> clients;  // 接続中のクライアント一覧
    private MessageRepository repository;

    // コンストラクタ
    public ChatServer()

    // メソッド
    public void start()                              // サーバ開始
    public void broadcast(String message)            // 全クライアントに送信
    public void removeClient(ClientHandler client)   // クライアント削除
    public void saveMessage(String username, String body)  // DB保存
}
```

**接続受付ループ：**
```java
public void start() {
    serverSocket = new ServerSocket(PORT);
    executor = Executors.newCachedThreadPool();

    while (true) {
        Socket socket = serverSocket.accept();
        ClientHandler handler = new ClientHandler(socket, this);
        clients.add(handler);
        executor.submit(handler);
    }
}
```

---

### 3.3 ClientHandler

**役割：** 個々のクライアントとの通信処理

```java
public class ClientHandler implements Runnable {
    private Socket socket;
    private ChatServer server;
    private PrintWriter writer;
    private BufferedReader reader;
    private String username;

    // コンストラクタ
    public ClientHandler(Socket socket, ChatServer server)

    // Runnable実装
    @Override
    public void run()

    // メソッド
    public void send(String message)   // このクライアントにメッセージ送信
    public String getUsername()
    private void close()               // リソース解放
}
```

**run() の処理フロー：**
```java
@Override
public void run() {
    try {
        // 1. ストリーム初期化
        writer = new PrintWriter(socket.getOutputStream(), true);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // 2. 最初の行でユーザー名受信 (JOIN:username)
        String joinMessage = reader.readLine();
        username = joinMessage.split(":")[1];

        // 3. 参加通知をブロードキャスト
        server.broadcast("SYSTEM:" + username + "が参加しました");

        // 4. メッセージ受信ループ
        String line;
        while ((line = reader.readLine()) != null) {
            server.broadcast(line);
            server.saveMessage(username, line.split(":")[1]);
        }
    } catch (IOException e) {
        // 切断
    } finally {
        // 5. 退出通知
        server.broadcast("SYSTEM:" + username + "が退出しました");
        server.removeClient(this);
        close();
    }
}
```

---

### 3.4 MessageRepository

**役割：** データベース操作 (JDBC)

```java
public class MessageRepository {
    private static final String URL = "jdbc:mysql://localhost:3306/chat";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    private Connection connection;

    // コンストラクタ
    public MessageRepository()

    // メソッド
    public void connect()                                    // DB接続
    public void save(String username, String body)           // メッセージ保存
    public List<Message> findRecent(int limit)               // 直近N件取得
    public void close()                                      // 接続クローズ
}
```

**テーブル定義：**
```sql
CREATE TABLE messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    body TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

**save() の実装例：**
```java
public void save(String username, String body) {
    String sql = "INSERT INTO messages (username, body) VALUES (?, ?)";
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setString(1, username);
        stmt.setString(2, body);
        stmt.executeUpdate();
    } catch (SQLException e) {
        System.err.println("メッセージ保存失敗: " + e.getMessage());
    }
}
```

---

### 3.5 Message (Model)

**役割：** メッセージデータを保持するDTO

```java
public class Message {
    private String username;
    private String body;
    private LocalDateTime timestamp;

    // コンストラクタ
    public Message(String username, String body, LocalDateTime timestamp)

    // Getter
    public String getUsername()
    public String getBody()
    public LocalDateTime getTimestamp()

    // フォーマット (クライアントへ送信する文字列形式)
    public String format()  // "username:body" 形式で返す
}
```

DB取得時に `ResultSet` から `Message` オブジェクトを生成し、履歴取得機能で使用する。

---

## 4. クラス図 (簡易版)

```
[クライアント側]

ClientMain
    │
    ▼
ChatFrame ◄──────────► ChatClient ◄───► [Socket]
    │                       │
    ├─ JTextArea            └─ 受信スレッド
    ├─ JTextField
    └─ JButton


[サーバ側]

ServerMain
    │
    ▼
ChatServer ◄───────────► MessageRepository ◄───► [MySQL]
    │                           │
    │                           ▼
    │                       Message (Model)
    │
    ├─ ClientHandler (Thread)
    ├─ ClientHandler (Thread)
    └─ ClientHandler (Thread)
           │
           ▼
        [Socket]
```

---

## 5. シーケンス図

### 5.1 接続時

```
ChatFrame           ChatClient          ChatServer          ClientHandler
  │                     │                    │                    │
  │ new ChatClient()    │                    │                    │
  │────────────────────►│                    │                    │
  │                     │ connect()          │                    │
  │                     │───────────────────►│                    │
  │                     │                    │ accept()           │
  │                     │                    │───────────────────►│
  │                     │ JOIN:username      │                    │
  │                     │───────────────────────────────────────►│
  │                     │                    │ broadcast(参加通知) │
  │                     │◄───────────────────────────────────────│
  │ appendMessage()     │                    │                    │
  │◄────────────────────│                    │                    │
```

### 5.2 メッセージ送信時

```
ChatFrame           ChatClient          ClientHandler        ChatServer
  │                     │                    │                    │
  │ send(message)       │                    │                    │
  │────────────────────►│                    │                    │
  │                     │ println(message)   │                    │
  │                     │───────────────────►│                    │
  │                     │                    │ broadcast()        │
  │                     │                    │───────────────────►│
  │                     │                    │                    │ saveMessage()
  │                     │                    │                    │────►[DB]
  │                     │◄───────────────────│                    │
  │ appendMessage()     │                    │                    │
  │◄────────────────────│                    │                    │
```

---

## 6. スレッド構成

| アプリ | スレッド | 役割 |
|--------|----------|------|
| クライアント | EDT (メイン) | GUI描画、イベント処理 |
| クライアント | 受信スレッド | サーバからのメッセージ受信 |
| サーバ | メインスレッド | 接続受付ループ |
| サーバ | ClientHandler × N | 各クライアントの通信処理 |

---

## 7. 注意点

### 7.1 スレッドセーフティ

- `ChatServer.clients` への追加・削除は `synchronized` で保護する
- `broadcast()` 実行中にクライアントが切断された場合の例外処理

### 7.2 リソース解放

- クライアント切断時は必ず `Socket`, `PrintWriter`, `BufferedReader` をクローズ
- サーバ終了時は `ExecutorService.shutdown()` を呼び出し