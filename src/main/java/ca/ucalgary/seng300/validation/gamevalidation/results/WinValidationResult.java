package ca.ucalgary.seng300.validation.gamevalidation.results;

public class WinValidationResult {

    private boolean hasWinner;
    private String winnerID;

    public WinValidationResult(boolean hasWinner, String winnerID) {
        this.hasWinner = hasWinner;
        this.winnerID = winnerID;
    }

    public boolean hasWinner() { return hasWinner; }

    public String getWinnerID() { return winnerID; }

}
