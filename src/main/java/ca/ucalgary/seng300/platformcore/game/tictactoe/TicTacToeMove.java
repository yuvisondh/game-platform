package ca.ucalgary.seng300.platformcore.game.tictactoe;


public class TicTacToeMove {
    private final int row;
    private final int col;
    private final String playerID;

    public TicTacToeMove(int row, int col, String playerID) {
        this.row = row;
        this.col = col;
        this.playerID = playerID;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public String getPlayerID() { return playerID; }

}
