package ca.ucalgary.seng300.validation.gamevalidation.stubs;

import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.gamevalidation.enums.GamePiece;

public class GameMove {

    private UserID playerID;
    private GridSpace destination;
    private GridSpace origin;
    private GamePiece destinationPiece;

    public GameMove(UserID playerID,GridSpace destination, GridSpace origin, GamePiece destinationPiece) {
        this.playerID = playerID;
        this.destination = destination;
        this.origin = origin;
        this.destinationPiece = destinationPiece;
    }

    public UserID getPlayerID() { return playerID; }

    public GridSpace getDestination() { return destination; }

    public GridSpace getOrigin() { return origin; }

    public GamePiece getDestinationPiece() { return destinationPiece; }

}
