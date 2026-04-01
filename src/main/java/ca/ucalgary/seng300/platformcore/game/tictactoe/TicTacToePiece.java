package ca.ucalgary.seng300.platformcore.game.tictactoe;

import ca.ucalgary.seng300.platformcore.game.Piece;

public enum TicTacToePiece implements Piece {
    X,
    O,
    EMPTY;

    @Override
    public boolean isEmpty() {
        return this == EMPTY;
    }

    @Override
    public Piece opposite() {
        return switch (this) {
            case X -> O;
            case O -> X;
            default -> EMPTY;
        };
    }

}
