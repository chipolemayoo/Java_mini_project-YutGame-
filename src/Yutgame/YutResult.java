package Yutgame;

public enum YutResult {
    DO("도", 1),
    GAE("개", 2),
    GEOL("걸", 3),
    YUT("윷", 4),
    MO("모", 5),
    BACK_DO("뒷도", -1);

    private final String label;
    private final int move;

    YutResult(String label, int move) {
        this.label = label;
        this.move = move;
    }

    public String getLabel() {
        return label;
    }

    public int getMove() {
        return move;
    }
}
