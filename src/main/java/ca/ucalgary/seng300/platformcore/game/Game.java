package main.java.ca.ucalgary.seng300.platformcore.game;

public abstract class Game {
    private final int ROW_SIZE;
    private final int COL_SIZE;
    protected Board board;
    protected final Player[] players;
    protected String lobbyId;

    protected Game(String lobbyID, int rowSize, int colSize, Player p1, Player p2) {
        this.lobbyId = lobbyID;
        ROW_SIZE = rowSize;
        COL_SIZE = colSize;
        players = new Player[]{p1, p2};
    }

    public int getColSize() {
        return COL_SIZE;
    }

    public int getRowSize() {
        return ROW_SIZE;
    }
}
