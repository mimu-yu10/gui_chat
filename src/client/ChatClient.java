package client;

import javax.swing.*;
import java.io.*;
import java.net.Socket;

// ここではUI側から入力されたユーザーのアクションなどに対してアクションを実行している。
// クラスのメンバ変数としてSocketや入出力ストリームを持つ。
public class ChatClient {
    private static final String HOST = "localhost";
    private static final int PORT = 12345;

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;
    private ChatFrame frame;

    public ChatClient(ChatFrame frame) {
        this.frame = frame;
    }

    public void connect(String username) throws IOException {
        // ハードコーディングした接続情報をもとにサーバーへ接続
        socket = new Socket(HOST, PORT);
        writer = new PrintWriter(socket.getOutputStream(), true);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // 参加メッセージ送信
        writer.println("JOIN:" + username);

        // 受信スレッド開始
        startReceiving();
    }

    public void send(String message) {
        if (writer != null) {
            writer.println(message);
        }
    }

    // 受信スレッドを作成することでリアルタイムを実現する
    private void startReceiving() {
        new Thread(() -> {
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    String msg = line;
                    // UI更新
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

    // 切断処理
    public void disconnect() {
        try {
            // リソース解放
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("切断エラー: " + e.getMessage());
        }
    }
}
