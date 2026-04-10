package ca.ucalgary.seng300.platformcore.game;

import java.io.Serializable;

public class GameMove implements Serializable {
    private static final long serialVersionUID = 1L;
    private GridSpace pos;

    private Piece serverAssignedPiece;

    public GameMove(GridSpace pos) {
        this.pos = pos;
    }

    public GameMove(GridSpace pos, Piece serverAssignedPiece) {
        this.pos = pos;
        this.serverAssignedPiece = serverAssignedPiece;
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
        return pos.toString() + " -> " + serverAssignedPiece;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (!obj.getClass().equals(this.getClass())) {
            return false;
        }
        GameMove move = (GameMove) obj;
        return pos.row == move.pos.row && pos.column == move.pos.column && serverAssignedPiece.equals(move.serverAssignedPiece);
    }
}
