package gamePC;

import java.util.ArrayList;
import java.util.Arrays;

public abstract class Game {
    private final int ROW_SIZE;
    private final int COL_SIZE;
    private Board board;

    private final ArrayList<Player> players;

    protected Game(int rowSize, int colSize, Player p1, Player p2) {
        ROW_SIZE = rowSize;
        COL_SIZE = colSize;
        players = new ArrayList<>(Arrays.asList(p1, p2));
    }

}
