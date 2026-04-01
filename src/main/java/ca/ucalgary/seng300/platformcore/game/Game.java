package ca.ucalgary.seng300.platformcore.game;

import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.GameType;

public abstract class Game {
    private GameType gameType;
    private final int ROW_SIZE;
    private final int COL_SIZE;
    protected Board board;
    protected final Player[] players;

    protected Game(GameType gameType, int rowSize, int colSize, Player p1, Player p2) {
        ROW_SIZE = rowSize;
        COL_SIZE = colSize;
        players = new Player[]{p1, p2};
    }

    public abstract void receiveData(String data);

    public abstract String sendData(String data);


    public int getColSize() {
        return COL_SIZE;
    }

    public int getRowSize() {
        return ROW_SIZE;
    }
}
