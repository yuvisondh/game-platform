package ca.ucalgary.seng300.validation.gamevalidation.stubs;
import ca.ucalgary.seng300.platformcore.game.Piece;


public class GameMove {

    private String playerID;
    private GridSpace destination;
    private GridSpace origin;
    private Piece destinationPiece;

    public GameMove(String playerID,GridSpace destination, GridSpace origin, Piece destinationPiece) {
        this.playerID = playerID;
        this.destination = destination;
        this.origin = origin;
        this.destinationPiece = destinationPiece;
    }

    public String getPlayerID() { return playerID; }

    public GridSpace getDestination() { return destination; }

    public GridSpace getOrigin() { return origin; }

    public Piece getDestinationPiece() { return destinationPiece; }

}
