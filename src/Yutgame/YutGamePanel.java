package Yutgame;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class YutGamePanel extends JPanel {

    private YutBoardPanel boardPanel;
    private YutPlayerPanel player1Panel;
    private YutPlayerPanel player2Panel;
    private JLabel statusLabel;
    private YutGame game;

    public YutGamePanel() {
        setLayout(new BorderLayout());

        boardPanel   = new YutBoardPanel();
        player1Panel = new YutPlayerPanel("플레이어 1");
        player2Panel = new YutPlayerPanel("플레이어 2");

        add(player1Panel, BorderLayout.WEST);
        add(boardPanel,   BorderLayout.CENTER);
        add(player2Panel, BorderLayout.EAST);

        statusLabel = new JLabel("게임을 시작합니다.", SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        add(statusLabel, BorderLayout.SOUTH);

        game = new YutGame(boardPanel, player1Panel, player2Panel, statusLabel);
        player1Panel.setGame(game, 0);
        player2Panel.setGame(game, 1);
        boardPanel.setGame(game);   // ← 보드에 게임 연결 (클릭 전달용)

        game.startGame();
    }
}
