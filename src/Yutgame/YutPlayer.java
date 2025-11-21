package Yutgame;

public class YutPlayer {

    private final String name;
    private final YutHorse[] horses;

    public YutPlayer(String name) {
        this.name = name;
        this.horses = new YutHorse[4];
        for (int i = 0; i < horses.length; i++) {
            horses[i] = new YutHorse(i);
        }
    }

    public String getName() {
        return name;
    }

    public int getHorseCount() {
        return horses.length;
    }

    public YutHorse getHorse(int index) {
        return horses[index];
    }

    public boolean hasWon() {
        for (YutHorse h : horses) {
            if (!h.isFinished()) {
                return false;
            }
        }
        return true;
    }
}
