package Yutgame;

public class YutHorse {

    private final int id;    // 0~3
    private int position;    // -1: 시작 대기, 0~19: 진행, 20: 골인
    private boolean finished;

    public YutHorse(int id) {
        this.id = id;
        this.position = -1;
        this.finished = false;
    }

    public int getId() {
        return id;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public boolean isFinished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }
}
