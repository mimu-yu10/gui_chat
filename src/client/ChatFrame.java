package client;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class ChatFrame extends JFrame {
    private JTextArea messageArea;
    private JTextField inputField;
    private JButton sendButton;
    private ChatClient client;
    private String username;

    public ChatFrame(String username) {
        this.username = username;

        // ウィンドウ設定
        setTitle("チャット - " + username);
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // メッセージ一覧
        messageArea = new JTextArea();
        messageArea.setEditable(false);
        add(new JScrollPane(messageArea), BorderLayout.CENTER);

        // 入力エリア
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        sendButton = new JButton("送信");
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        // 送信イベント
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        // サーバ接続
        client = new ChatClient(this);
        try {
            client.connect(username);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "接続失敗: " + e.getMessage());
            System.exit(1);
        }

        setVisible(true);
    }

    public void appendMessage(String message) {
        messageArea.append(message + "\n");
        // 自動スクロール
        messageArea.setCaretPosition(messageArea.getDocument().getLength());
    }

    private void sendMessage() {
        String text = inputField.getText();
        if (!text.isEmpty()) {
            client.send(username + ":" + text);
            inputField.setText("");
        }
    }
}
