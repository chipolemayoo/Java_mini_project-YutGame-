package Yutgame;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class YutApplication {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Swing YutNori");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            YutGamePanel gamePanel = new YutGamePanel();
            frame.add(gamePanel);

            frame.pack();
            frame.setSize(1000, 700);          // 창 크기 크게
            frame.setLocationRelativeTo(null); // 화면 가운데
            frame.setVisible(true);
        });
    }
}