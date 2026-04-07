package ca.ucalgary.seng300.platformcore.game;

import ca.ucalgary.seng300.validation.account.records.UserID;

public class GameMove {
    private UserID playerID;
    private GridSpace destination;
    private Piece destinationPiece;

    public GameMove(UserID playerID, GridSpace destination, Piece destinationPiece) {
        this.playerID = playerID;
        this.destination = destination;
        this.destinationPiece = destinationPiece;
    }

    public UserID getPlayerID() { return playerID; }

    public GridSpace getDestination() { return destination; }

    public Piece getDestinationPiece() { return destinationPiece; }

    public void setDestinationPiece(Piece piece) {
        this.destinationPiece = piece;
    }

    public void setRow(int row) {
        this.destination.row = row;
    }
}
