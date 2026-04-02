package ca.ucalgary.seng300.validation.gamevalidation.enums;

import ca.ucalgary.seng300.platformcore.game.Piece;

public enum GamePiece implements Piece {

    RED,
    YELLOW,
    X,
    O,
    EMPTY;

    @Override
    public char getSymbol() {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public Piece opposite() {
        return null;
    }
}
