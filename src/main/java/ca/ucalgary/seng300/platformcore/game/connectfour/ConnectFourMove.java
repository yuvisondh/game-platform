package ca.ucalgary.seng300.platformcore.game.connectfour;

public class ConnectFourMove {
    private final int col;
    private final String playerID;

    public ConnectFourMove(int col, String playerID) {
        this.col = col;
        this.playerID = playerID;
    }

    public int getCol() {
        return col;
    }

    public String getPlayerID() {
        return playerID;
    }
}
