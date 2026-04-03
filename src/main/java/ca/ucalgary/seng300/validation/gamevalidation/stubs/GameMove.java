package ca.ucalgary.seng300.validation.gamevalidation.stubs;

import ca.ucalgary.seng300.validation.gamevalidation.enums.GamePiece;

public class GameMove {

    private int playerID;
    private GridSpace destination;
    private GridSpace origin;
    private GamePiece destinationPiece;

    public GameMove(int playerID,GridSpace destination, GridSpace origin, GamePiece destinationPiece) {
        this.playerID = playerID;
        this.destination = destination;
        this.origin = origin;
        this.destinationPiece = destinationPiece;
    }

    public int getPlayerID() { return playerID; }

    public GridSpace getDestination() { return destination; }

    public GridSpace getOrigin() { return origin; }

    public GamePiece getDestinationPiece() { return destinationPiece; }

}
