package Yutgame;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JLabel;

public class YutGame {

    private final YutBoardPanel boardPanel;
    private final YutPlayerPanel[] playerPanels;
    private final YutPlayer[] players;
    private final JLabel statusLabel;

    private int currentPlayerIndex;
    private boolean gameOver;
    private final Random random = new Random();

    private Integer remainingMove = null;

    private static final int GOAL_INDEX = 99; 
    
    // 인덱스 상수
    private static final int START_INDEX = 0;  // 우하단 (시작점)
    private static final int CORNER_TR   = 5;  // 우상단
    private static final int CORNER_TL   = 10; // 좌상단
    private static final int CORNER_BL   = 15; // 좌하단
    private static final int CENTER      = 22; // 중앙
    private static final int LAST_IDX    = 19; // 외곽 마지막 칸

    public YutGame(YutBoardPanel boardPanel,
                   YutPlayerPanel player1Panel,
                   YutPlayerPanel player2Panel,
                   JLabel statusLabel) {
        this.boardPanel = boardPanel;
        this.playerPanels = new YutPlayerPanel[]{player1Panel, player2Panel};
        this.statusLabel = statusLabel;
        this.players = new YutPlayer[]{
                new YutPlayer(player1Panel.getPlayerName()),
                new YutPlayer(player2Panel.getPlayerName())
        };
        this.gameOver = false;
    }

    public void startGame() {
        currentPlayerIndex = random.nextInt(2);
        setStatus("게임 시작! 선공은 " + players[currentPlayerIndex].getName() + " 입니다.");
        remainingMove = null;
        updateTurnButtons();
        refreshUI();
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    private void updateTurnButtons() {
        for (int i = 0; i < playerPanels.length; i++) {
            boolean isMyTurn = (i == currentPlayerIndex);
            boolean needToThrow = (remainingMove == null);
            playerPanels[i].setThrowEnabled(!gameOver && isMyTurn && needToThrow);
        }
    }

    private void refreshUI() {
        boardPanel.updateBoard(players);
        for (int i = 0; i < players.length; i++) {
            playerPanels[i].updateHorseStatus(players[i]);
        }
    }

    public void throwYut(int playerIndex) {
        if (gameOver) return;
        if (playerIndex != currentPlayerIndex) return;
        if (remainingMove != null) {
            setStatus("이미 윷을 던졌습니다. 이동할 말을 선택하세요.");
            return;
        }

        YutResult result = YutThrower.throwYut();
        boardPanel.displayResult(result.getLabel());
        remainingMove = result.getMove();
        
        updateTurnButtons();
        setStatus(result.getLabel() + " (" + result.getMove() + "칸)! 이동할 말을 선택해주세요.");
    }

    public void handleCellClick(int cellIndex) {
        if (gameOver) return;

        YutPlayer current = players[currentPlayerIndex];
        for (int i = 0; i < current.getHorseCount(); i++) {
            YutHorse h = current.getHorse(i);
            if (!h.isFinished() && h.getPosition() == cellIndex) {
                if (remainingMove != null) {
                    processMove(i);
                } else {
                    setStatus("먼저 윷을 던져주세요.");
                }
                return;
            }
        }
    }

    public void processMove(int horseIndex) {
        if (remainingMove == null) return;

        YutPlayer current = players[currentPlayerIndex];
        YutPlayer opponent = players[1 - currentPlayerIndex];

        boolean captured = moveHorse(current, opponent, horseIndex, remainingMove);
        
        boolean extraTurn = (remainingMove == 4 || remainingMove == 5); 
        
        if (captured) {
            extraTurn = true;
            setStatus("상대 말을 잡았습니다! 한 번 더 던지세요.");
        }

        remainingMove = null;
        refreshUI();

        if (current.hasWon()) {
            gameOver = true;
            updateTurnButtons();
            setStatus(current.getName() + " 님이 승리했습니다!");
            return;
        }

        if (!extraTurn) {
            currentPlayerIndex = 1 - currentPlayerIndex;
            setStatus(players[currentPlayerIndex].getName() + "님의 차례입니다.");
        } else {
            if (!captured) setStatus("한 번 더 던지세요!");
        }

        updateTurnButtons();
    }

    private boolean moveHorse(YutPlayer current, YutPlayer opponent,
                              int horseIndex, int move) {
        
        YutHorse mainHorse = current.getHorse(horseIndex);
        if (mainHorse.isFinished()) return false;

        int currentPos = mainHorse.getPosition();
        
        List<YutHorse> movingHorses = new ArrayList<>();
        if (currentPos == -1) {
            movingHorses.add(mainHorse);
        } else {
            for (int i = 0; i < current.getHorseCount(); i++) {
                YutHorse h = current.getHorse(i);
                if (!h.isFinished() && h.getPosition() == currentPos) {
                    movingHorses.add(h);
                }
            }
        }

        int nextPos = calculateTargetPosition(currentPos, move);

        for (YutHorse h : movingHorses) {
            if (nextPos == GOAL_INDEX) {
                h.setPosition(GOAL_INDEX);
                h.setFinished(true);
            } else {
                h.setPosition(nextPos);
            }
        }

        // 잡기 로직
        boolean captured = false;
        if (nextPos != GOAL_INDEX && nextPos != -1) {
            for (int i = 0; i < opponent.getHorseCount(); i++) {
                YutHorse enemy = opponent.getHorse(i);
                if (!enemy.isFinished() && enemy.getPosition() == nextPos) {
                    enemy.setPosition(-1);
                    enemy.setFinished(false);
                    captured = true;
                }
            }
        }
        return captured;
    }

    private int calculateTargetPosition(int startPos, int move) {
        // 1. 신규 말
        if (startPos == -1) {
            if (move == -1) return START_INDEX; // 뒷도 -> 0번
            return move; // 도(1) -> 1번
        }

        // 2. 뒷도 처리
        if (move == -1) {
            if (startPos == START_INDEX) return LAST_IDX; // 0 -> 19
            if (startPos == GOAL_INDEX) return LAST_IDX;
            
            // 지름길 역행
            if (startPos == 20) return CORNER_TR; // 5
            if (startPos == 25) return CORNER_TL; // 10
            if (startPos == 27) return CENTER;    // 22
            
            return startPos - 1;
        }

        // 3. 전진
        int current = startPos;
        
        // 이미 0번(시작점)에 있는 상태에서 1칸이라도 더 가면 골인
        if (current == START_INDEX) {
             return GOAL_INDEX;
        }

        for (int i = 0; i < move; i++) {
            if (current == GOAL_INDEX) break;

            // [수정] 코너 진입 시 무조건 지름길(최단거리)로 자동 진입 (선택권 없음)
            if (i == 0) {
                if (current == CORNER_TR) { current = 20; continue; } 
                if (current == CORNER_TL) { current = 25; continue; } 
                if (current == CENTER)    { current = 27; continue; } 
            }

            current = getNextStep(current);
        }
        return current;
    }

    // [핵심 수정] 다음 칸 로직
    private int getNextStep(int pos) {
        // 외곽선 (0~19)
        if (pos < LAST_IDX) return pos + 1;
        if (pos == LAST_IDX) return START_INDEX; // 19 -> 0 (한 바퀴 완주)

        // 대각선 A (5 -> 20 ... -> 15)
        if (pos == 20) return 21;
        if (pos == 21) return 22;
        if (pos == 22) return 23;
        if (pos == 23) return 24;
        if (pos == 24) return CORNER_BL;

        // 대각선 B (10 -> 25 ... -> 28 -> 골인)
        if (pos == 25) return 26;
        if (pos == 26) return 22;
        if (pos == 27) return 28;
        
        // [수정] 28번(대각선 마지막) 다음은 0번이 아니라 바로 골인 처리
        // 이렇게 해야 대각선 타고 내려와서 멈추지 않고 끝납니다.
        if (pos == 28) return GOAL_INDEX; 

        // 0번에서 getNextStep이 호출되면 골인 (calculateTargetPosition에서 처리되지만 안전장치)
        if (pos == START_INDEX) return GOAL_INDEX;

        return GOAL_INDEX;
    }
}