package ca.ucalgary.seng300.validation.gamevalidation.results;

import ca.ucalgary.seng300.validation.account.records.UserID;

public class WinValidationResult {

    private boolean hasWinner;
    private UserID winnerID;

    public WinValidationResult(boolean hasWinner, UserID winnerID) {
        this.hasWinner = hasWinner;
        this.winnerID = winnerID;
    }

    public boolean hasWinner() { return hasWinner; }

    public UserID getWinnerID() { return winnerID; }

}
