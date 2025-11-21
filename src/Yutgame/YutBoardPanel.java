package Yutgame;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class YutBoardPanel extends JPanel {

    public static final int GOAL_INDEX = 99;

    private JLabel resultLabel;
    private JPanel boardArea;
    private JPanel[] stationPanels;
    private YutGame game;
    
    private final Point[] coordinates = new Point[29];

    // [테마 색상: 마법의 숲]
    private final Color BG_TOP = new Color(135, 206, 235);    // 하늘색 (위쪽)
    private final Color BG_BOTTOM = new Color(34, 139, 34);   // 숲 초록색 (아래쪽)
    private final Color PATH_COLOR = new Color(210, 180, 140); // 흙길 색
    private final Color NODE_COLOR = new Color(255, 223, 0);   // 황금색 (일반 말판)
    private final Color NODE_GLOW = new Color(255, 255, 200);  // 빛나는 효과

    public YutBoardPanel() {
        setLayout(new BorderLayout());
        // 배경은 paintComponent에서 그라데이션 처리함

        resultLabel = new JLabel("Magic Yutnori", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 28)); // 조금 더 캐주얼한 폰트
        resultLabel.setForeground(new Color(0, 50, 0));
        resultLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(resultLabel, BorderLayout.NORTH);

        boardArea = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawForestBoard(g);
            }
        };
        boardArea.setLayout(null); 
        boardArea.setOpaque(false); 
        add(boardArea, BorderLayout.CENTER);

        initCoordinates();
        initStations();
    }

    private void initCoordinates() {
        int width = 500;
        int height = 500;
        int startX = 50;
        int startY = 50;
        int gap = width / 5;

        // 좌표 계산 로직 (기존과 동일)
        coordinates[0] = new Point(startX + width, startY + height);
        for(int i=1; i<=4; i++) coordinates[i] = new Point(startX + width, startY + height - (gap * i));
        coordinates[5] = new Point(startX + width, startY);
        for(int i=1; i<=4; i++) coordinates[5+i] = new Point(startX + width - (gap * i), startY);
        coordinates[10] = new Point(startX, startY);
        for(int i=1; i<=4; i++) coordinates[10+i] = new Point(startX, startY + (gap * i));
        coordinates[15] = new Point(startX, startY + height);
        for(int i=1; i<=4; i++) coordinates[15+i] = new Point(startX + (gap * i), startY + height);

        int centerX = startX + width / 2;
        int centerY = startY + height / 2;
        
        coordinates[20] = new Point(startX + width - gap, startY + gap);
        coordinates[21] = new Point(startX + width - gap * 2, startY + gap * 2);
        coordinates[22] = new Point(centerX, centerY);
        coordinates[23] = new Point(startX + gap * 2, startY + height - gap * 2);
        coordinates[24] = new Point(startX + gap, startY + height - gap);
        
        coordinates[25] = new Point(startX + gap, startY + gap);
        coordinates[26] = new Point(startX + gap * 2, startY + gap * 2);
        coordinates[27] = new Point(startX + width - gap * 2, startY + height - gap * 2);
        coordinates[28] = new Point(startX + width - gap, startY + height - gap);
    }

    private void initStations() {
        stationPanels = new JPanel[29];
        int stationSize = 70; 

        for (int i = 0; i < 29; i++) {
            if (coordinates[i] == null) continue;
            Point p = coordinates[i];	

            JPanel station = new JPanel();
            station.setLayout(new GridBagLayout()); 
            station.setBounds(p.x - stationSize/2, p.y - stationSize/2, stationSize, stationSize);
            station.setOpaque(false);

            final int index = i;
            station.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (game != null) {
                        game.handleCellClick(index);
                    }
                }
            });

            stationPanels[i] = station;
            boardArea.add(station);
        }
    }

    // [디자인 핵심] 마법의 숲 테마 그리기
    private void drawForestBoard(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. 배경: 숲 느낌의 그라데이션 (위쪽 하늘 -> 아래쪽 풀숲)
        GradientPaint gp = new GradientPaint(
                0, 0, new Color(120, 200, 100), // 연한 초록
                0, getHeight(), new Color(34, 100, 34) // 진한 숲 초록
        );
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // 2. 장식: 잔디나 꽃 느낌 (랜덤하게 점 찍기 or 패턴) - 여기선 심플하게 생략하거나 큰 원으로 표현
        g2.setColor(new Color(255, 255, 255, 30)); // 투명한 흰색 빛
        g2.fillOval(100, 100, 400, 400); // 중앙 하이라이트

        // 3. 길 (Path): 흙길 느낌
        g2.setColor(PATH_COLOR);
        g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // 두꺼운 길
        drawPath(g2, 0, 19, true);
        g2.drawLine(coordinates[5].x, coordinates[5].y, coordinates[15].x, coordinates[15].y);
        g2.drawLine(coordinates[10].x, coordinates[10].y, coordinates[0].x, coordinates[0].y);
        
        // 길 테두리 (얇게)
        g2.setColor(new Color(139, 69, 19)); 
        g2.setStroke(new BasicStroke(2));
        drawPath(g2, 0, 19, true);
        g2.drawLine(coordinates[5].x, coordinates[5].y, coordinates[15].x, coordinates[15].y);
        g2.drawLine(coordinates[10].x, coordinates[10].y, coordinates[0].x, coordinates[0].y);

        // 4. 말판 (Stations)
        for (int i = 0; i < 29; i++) {
            Point p = coordinates[i];
            int r = 46; 

            // 코너 및 중앙: 특별한 이미지나 큰 아이콘
            if (i == 0 || i == 5 || i == 10 || i == 15 || i == 22) {
                drawSpecialCorner(g2, p.x, p.y, r, i);
            } else {
                // 일반 칸: 마법 룬 돌멩이 느낌
                // 그림자
                g2.setColor(new Color(0, 0, 0, 50));
                g2.fillOval(p.x - r/2 + 3, p.y - r/2 + 3, r, r);
                
                // 본체 (황금색)
                g2.setColor(NODE_COLOR);
                g2.fillOval(p.x - r/2, p.y - r/2, r, r);
                
                // 하이라이트 (입체감)
                g2.setColor(NODE_GLOW);
                g2.fillOval(p.x - r/2 + 5, p.y - r/2 + 5, r - 15, r - 15);
                
                // 테두리
                g2.setColor(new Color(184, 134, 11));
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(p.x - r/2, p.y - r/2, r, r);
                
                // 문양 (X 표시)
                g2.setColor(new Color(184, 134, 11));
                g2.setStroke(new BasicStroke(3));
                g2.drawLine(p.x - 5, p.y - 5, p.x + 5, p.y + 5);
                g2.drawLine(p.x + 5, p.y - 5, p.x - 5, p.y + 5);
            }
        }
    }
    
    // 코너에 이미지/아이콘 그리는 메서드
    private void drawSpecialCorner(Graphics2D g2, int x, int y, int size, int index) {
        int r = size + 10; // 코너는 좀 더 크게
        
        // 받침대 그리기
        g2.setColor(new Color(139, 69, 19)); // 나무 색
        g2.fillOval(x - r/2, y - r/2, r, r);
        g2.setColor(new Color(205, 133, 63)); // 밝은 나무
        g2.fillOval(x - r/2 + 3, y - r/2 + 3, r - 6, r - 6);
        
        // 여기에 나중에 g2.drawImage(...)를 사용하여 실제 캐릭터/아이콘 이미지를 넣으면 됩니다.
        // 지금은 도형으로 '동물'이나 '아이콘' 느낌을 냅니다.
        
        g2.setColor(Color.WHITE);
        String label = "";
        Color iconColor = Color.GRAY;

        switch(index) {
            case 0: // START (우하단)
                label = "START"; 
                iconColor = new Color(255, 100, 100); // 빨강 (너구리?)
                break;
            case 5: // 우상단
                label = "1/4"; 
                iconColor = new Color(100, 200, 255); // 파랑 (펭귄?)
                break;
            case 10: // 좌상단
                label = "Half";
                iconColor = new Color(255, 255, 100); // 노랑 (병아리?)
                break;
            case 15: // 좌하단
                label = "3/4";
                iconColor = new Color(200, 100, 255); // 보라 (부엉이?)
                break;
            case 22: // 중앙
                label = "CENTER";
                iconColor = new Color(255, 165, 0); // 주황 (호랑이?)
                break;
        }

        // 아이콘 배경 (동그라미)
        g2.setColor(iconColor);
        g2.fillOval(x - r/2 + 10, y - r/2 + 10, r - 20, r - 20);
        
        // 텍스트/심볼
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(label);
        g2.drawString(label, x - w/2, y + 5);
    }

    private void drawPath(Graphics2D g2, int start, int end, boolean loop) {
        for (int i = start; i < end; i++) {
            g2.drawLine(coordinates[i].x, coordinates[i].y, coordinates[i+1].x, coordinates[i+1].y);
        }
        if (loop) {
            g2.drawLine(coordinates[end].x, coordinates[end].y, coordinates[start].x, coordinates[start].y);
        }
    }

    public void setGame(YutGame game) {
        this.game = game;
    }

    public void displayResult(String result) {
        resultLabel.setText("Result : " + result);
    }

    public void updateBoard(YutPlayer[] players) {
        for (JPanel station : stationPanels) {
            if(station != null) station.removeAll();
        }

        for (int p = 0; p < players.length; p++) {
            YutPlayer player = players[p];
            Color pColor = (p == 0) ? Color.RED : Color.BLUE;
            
            for (int h = 0; h < player.getHorseCount(); h++) {
                YutHorse horse = player.getHorse(h);
                int pos = horse.getPosition();

                if (!horse.isFinished() && pos >= 0 && pos < 29) {
                    JPanel token = new JPanel();
                    token.setPreferredSize(new Dimension(30, 30)); 
                    token.setBackground(pColor);
                    token.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
                    token.setToolTipText(player.getName() + " 말 " + h);
                    
                    final int currentPos = pos;
                    token.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mousePressed(MouseEvent e) {
                            if (game != null) {
                                game.handleCellClick(currentPos);
                            }
                        }
                    });
                    
                    stationPanels[pos].add(token);
                }
            }
        }
        
        boardArea.revalidate();
        boardArea.repaint();
    }
}