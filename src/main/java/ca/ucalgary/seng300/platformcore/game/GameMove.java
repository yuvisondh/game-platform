package ca.ucalgary.seng300.platformcore.game;

import ca.ucalgary.seng300.validation.account.records.UserID;

public class GameMove {
    private UserID playerID;
    private GridSpace destination;
    private GridSpace origin;
    private Piece destinationPiece;

    public GameMove(UserID playerID,GridSpace destination, GridSpace origin, Piece destinationPiece) {
        this.playerID = playerID;
        this.destination = destination;
        this.origin = origin;
        this.destinationPiece = destinationPiece;
    }

    public UserID getPlayerID() { return playerID; }

    public GridSpace getDestination() { return destination; }

    public GridSpace getOrigin() { return origin; }

    public Piece getDestinationPiece() { return destinationPiece; }
}
