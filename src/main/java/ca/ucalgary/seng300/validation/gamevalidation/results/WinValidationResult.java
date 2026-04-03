package ca.ucalgary.seng300.validation.gamevalidation.results;

public class WinValidationResult {

    private boolean hasWinner;
    private boolean isTie;
    private String winnerID;

    public WinValidationResult(boolean hasWinner, boolean isTie, String winnerID) {
        this.hasWinner = hasWinner;
        this.isTie = isTie;
        this.winnerID = winnerID;
    }

    public boolean hasWinner() { return hasWinner; }

    public boolean isTie() { return isTie; }

    public String getWinnerID() { return winnerID; }

}
