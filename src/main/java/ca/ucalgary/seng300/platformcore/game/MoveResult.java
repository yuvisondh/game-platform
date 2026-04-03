package ca.ucalgary.seng300.platformcore.game;

import ca.ucalgary.seng300.validation.account.records.UserID;

public abstract class MoveResult {
    private final boolean accepted;
    private final String errorMessage;
    private final boolean hasWinner;
    private final UserID winnerID;
    private final UserID loserID;

    // single constructor takes everything
    protected MoveResult(boolean accepted, String errorMessage,
                         boolean hasWinner, UserID winnerID, UserID loserID) {
        this.accepted = accepted;
        this.errorMessage = errorMessage;
        this.hasWinner = hasWinner;
        this.winnerID = winnerID;
        this.loserID = loserID;
    }

    public boolean isAccepted() { return accepted; }
    public String getErrorMessage() { return errorMessage; }
    public boolean hasWinner() { return hasWinner; }
    public UserID getWinnerID() { return winnerID; }
    public UserID getLoserID() { return loserID; }

}
