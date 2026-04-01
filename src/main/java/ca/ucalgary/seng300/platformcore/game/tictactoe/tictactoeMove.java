package ca.ucalgary.seng300.platformcore.game.tictactoe;

import ca.ucalgary.seng300.platformcore.game.MoveResult;

public class tictactoeMove extends MoveResult {
    private final int row;
    private final int col;
    private final String playerID;

    // invalid move
    public tictactoeMove(int row, int col, String playerID, String errorMessage) {
        super(false, errorMessage, false, null, null);
        this.row = row;
        this.col = col;
        this.playerID = playerID;
    }

    // valid move, no winner
    public tictactoeMove(int row, int col, String playerID) {
        super(true, null, false, null, null);
        this.row = row;
        this.col = col;
        this.playerID = playerID;
    }

    // valid move, winner found
    public tictactoeMove(int row, int col, String playerID,
                         String winnerID, String loserID) {
        super(true, null, true, winnerID, loserID);
        this.row = row;
        this.col = col;
        this.playerID = playerID;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public String getPlayerID() { return playerID; }

}
