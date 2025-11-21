package Yutgame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;

public class YutPlayerPanel extends JPanel {

    private JLabel nameLabel;
    private JLabel avatarLabel;
    private JButton throwButton;

    private JRadioButton[] horseButtons;
    private ButtonGroup horseGroup;

    private YutGame game;
    private int playerIndex;

    public YutPlayerPanel(String name) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(180, 0));

        nameLabel = new JLabel(name, SwingConstants.CENTER);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(nameLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());

        avatarLabel = new JLabel("아바타", SwingConstants.CENTER);
        avatarLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        avatarLabel.setPreferredSize(new Dimension(120, 120));
        centerPanel.add(avatarLabel, BorderLayout.CENTER);

        JPanel horsePanel = new JPanel(new GridLayout(2, 2));
        horseButtons = new JRadioButton[4];
        horseGroup = new ButtonGroup();

        for (int i = 0; i < 4; i++) {
            horseButtons[i] = new JRadioButton("말 " + i);
            horseButtons[i].setFont(new Font("SansSerif", Font.PLAIN, 11));
            
            // [중요] 라디오 버튼의 포커스 표시 제거 (클릭 시 깔끔하게 보이기 위함)
            horseButtons[i].setFocusPainted(false);
            
            horseGroup.add(horseButtons[i]);
            horsePanel.add(horseButtons[i]);
        }
        // 초기 선택 상태 해제 (아무것도 선택 안 된 상태가 더 자연스러움)
        // horseGroup.clearSelection(); 

        centerPanel.add(horsePanel, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        throwButton = new JButton("윷 던지기");
        add(throwButton, BorderLayout.SOUTH);
    }

    public void setGame(YutGame game, int playerIndex) {
        this.game = game;
        this.playerIndex = playerIndex;

        // 1. 윷 던지기 버튼 연결 (이름 변경: handleThrow -> throwYut)
        throwButton.addActionListener(e -> {
            if (game != null) {
                game.throwYut(playerIndex);
            }
        });

        // 2. 말(라디오 버튼) 클릭 시 이동 이벤트 연결
        for (int i = 0; i < horseButtons.length; i++) {
            final int horseIdx = i;
            horseButtons[i].addActionListener(e -> {
                // 게임이 진행 중이고, 이 패널이 현재 턴인 플레이어의 것이라면
                if (game != null) {
                    // 라디오 버튼을 누르면 해당 말을 출발(이동) 시도
                    game.processMove(horseIdx);
                    
                    // 이동 후 라디오 버튼 선택 상태를 초기화 (다음 턴을 위해)
                    horseGroup.clearSelection();
                }
            });
        }
    }

    public void setThrowEnabled(boolean enabled) {
        throwButton.setEnabled(enabled);
    }

    public String getPlayerName() {
        return nameLabel.getText();
    }

    // 기존 코드 유지 (필요한 경우 사용)
    public int getSelectedHorseIndex() {
        for (int i = 0; i < horseButtons.length; i++) {
            if (horseButtons[i].isVisible() && horseButtons[i].isSelected()) {
                return i;
            }
        }
        return -1;
    }

    public void setSelectedHorseIndex(int index) {
        if (index >= 0 && index < horseButtons.length && horseButtons[index].isVisible()) {
            horseButtons[index].setSelected(true);
        }
    }

    public void updateHorseStatus(YutPlayer player) {
        for (int i = 0; i < player.getHorseCount(); i++) {
            YutHorse h = player.getHorse(i);

            // 골인했거나, 윷판 위에 있는 말(Position >= 0)은 라디오 버튼 숨김
            // -> 즉, 라디오 버튼은 "대기 중인 말(새로운 말)"만 보여줍니다.
            if (h.isFinished() || h.getPosition() >= 0) {
                horseButtons[i].setVisible(false);
            } else {
                horseButtons[i].setVisible(true);
                horseButtons[i].setEnabled(true); 
            }
        }
    }
}