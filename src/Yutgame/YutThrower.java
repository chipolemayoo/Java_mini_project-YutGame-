package Yutgame;

import java.util.Random;

public class YutThrower {

    private static final YutResult[] results = YutResult.values();
    private static final Random random = new Random();

    public static YutResult throwYut() {
        int index = random.nextInt(results.length);
        return results[index];
    }
}
