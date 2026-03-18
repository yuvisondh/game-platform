package ca.ucalgary.seng300.validation.gamevalidation;

public class GameMove {

    private int playerID;
    private GridSpace destination;
    private GridSpace origin;
    private GamePiece gamePiece;

    public GameMove(int playerID,GridSpace destination, GridSpace origin, GamePiece gamePiece) {
        this.playerID = playerID;
        this.destination = destination;
        this.origin = origin;
        this.gamePiece = gamePiece;
    }

    public int getPlayerID() { return playerID; }

    public GridSpace getDestination() { return destination; }

    public GridSpace getOrigin() { return origin; }

    public GamePiece getGamePiece() { return gamePiece; }

}
