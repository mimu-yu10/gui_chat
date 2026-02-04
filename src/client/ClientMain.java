package client;

import javax.swing.*;

// クライアントアプリケーションのエントリーポイント
public class ClientMain {
    public static void main(String[] args) {
        // ユーザー名: 引数があればそれを使用、なければダイアログで入力
        String username;
        if (args.length > 0) {
            username = args[0].trim();
        } else {
            username = JOptionPane.showInputDialog("ユーザー名を入力してください");
        }

        if (username == null || username.trim().isEmpty()) {
            System.out.println("キャンセルされました");
            System.exit(0);
        }

        // ChatFrame起動
        SwingUtilities.invokeLater(() -> new ChatFrame(username.trim()));
    }
}
