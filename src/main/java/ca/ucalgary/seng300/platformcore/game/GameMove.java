package ca.ucalgary.seng300.platformcore.game;

public class GameMove {
    private GridSpace pos;

    private Piece serverAssignedPiece;

    public GameMove(GridSpace pos) {
        this.pos = pos;
    }

    public GridSpace getPos() { return pos; }

    public Piece getServerAssignedPiece() { return serverAssignedPiece; }

    public void setServerAssignedPiece(Piece piece) {
        this.serverAssignedPiece = piece;
    }

    public void setRow(int row) {
        this.pos.row = row;
    }

    public String toString() {
        return pos.toString();
    }
}
