package ca.ucalgary.seng300.platformcore.game;

public abstract class MoveResult {
    private final boolean accepted;
    private final String errorMessage;
    private final boolean hasWinner;
    private final String winnerID;
    private final String loserID;

    // single constructor takes everything
    protected MoveResult(boolean accepted, String errorMessage,
                         boolean hasWinner, String winnerID, String loserID) {
        this.accepted = accepted;
        this.errorMessage = errorMessage;
        this.hasWinner = hasWinner;
        this.winnerID = winnerID;
        this.loserID = loserID;
    }

    public boolean isAccepted() { return accepted; }
    public String getErrorMessage() { return errorMessage; }
    public boolean hasWinner() { return hasWinner; }
    public String getWinnerID() { return winnerID; }
    public String getLoserID() { return loserID; }

}
