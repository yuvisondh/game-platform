package ca.ucalgary.seng300.platformcore.game.connectfour;

import ca.ucalgary.seng300.platformcore.game.Piece;

public enum ConnectFourPiece implements Piece {
    RED,
    YELLOW,
    EMPTY;

    @Override
    public boolean isEmpty() {
        return this == EMPTY;
    }

    @Override
    public Piece opposite() {
        return switch (this) {
            case RED -> YELLOW;
            case YELLOW -> RED;
            default -> EMPTY;
        };
    }

    @Override
    public String toString() {
        return switch (this) {
            case RED -> "RED";
            case YELLOW -> "YELLOW";
            case EMPTY -> "EMPTY";
        };
    }

    @Override
    public char getSymbol() {
        return switch (this) {
            case RED -> 'R';
            case YELLOW -> 'Y';
            case EMPTY -> ' ';
        };
    }
}
