package ca.ucalgary.seng300.validation.gamevalidation.results;

public class WinValidationResult {

    private boolean hasWinner;
    private int winnerID;

    public WinValidationResult(boolean hasWinner, int winnerID) {
        this.hasWinner = hasWinner;
        this.winnerID = winnerID;
    }

    public boolean hasWinner() { return hasWinner; }

    public int getWinnerID() { return winnerID; }

}
