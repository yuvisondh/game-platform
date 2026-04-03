package ca.ucalgary.seng300.platformcore.game.tictactoe;

import ca.ucalgary.seng300.platformcore.game.MoveResult;
import ca.ucalgary.seng300.validation.account.records.UserID;

public class TicTacToeResult extends MoveResult {
    private final int row;
    private final int col;
    private final UserID playerID;

    //invalid move
    public TicTacToeResult(int row, int col, UserID playerID, String errorMessage) {
        super(false, errorMessage, false, null, null);
        this.row = row;
        this.col = col;
        this.playerID = playerID;
    }

    // valid move, no winner
    public TicTacToeResult(int row, int col, UserID playerID) {
        super(true, null, false, null, null);
        this.row = row;
        this.col = col;
        this.playerID = playerID;
    }

    // valid move, winner found
    public TicTacToeResult(int row, int col, UserID playerID,
                           UserID winnerID, UserID loserID) {
        super(true, null, true, winnerID, loserID);
        this.row = row;
        this.col = col;
        this.playerID = playerID;
    }

    public int getRow() {
        return row;
    }
    public int getCol() {
        return col;
    }
    public UserID getPlayerID() {
        return playerID;
    }
}
