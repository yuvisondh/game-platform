package ca.ucalgary.seng300.platformcore.game.connectfour;

import ca.ucalgary.seng300.platformcore.game.MoveResult;
import ca.ucalgary.seng300.validation.account.records.UserID;

public class ConnectFourResult extends MoveResult {
    private final int col;
    private final UserID playerID;

    public ConnectFourResult(int col, UserID playerID, String errorMessage) {
        super(false, errorMessage, false, null, null);
        this.col = col;
        this.playerID = playerID;
    }

    public ConnectFourResult(int col, UserID playerID) {
        super(true, null, false, null, null);
        this.col = col;
        this.playerID = playerID;
    }

    public ConnectFourResult(int col, UserID playerID, UserID winnerID, UserID loserID) {
        super(true, null, true, winnerID, loserID);
        this.col = col;
        this.playerID = playerID;
    }

    public int getCol() {
        return col;
    }

    public UserID getPlayerID() {
        return playerID;
    }
}
