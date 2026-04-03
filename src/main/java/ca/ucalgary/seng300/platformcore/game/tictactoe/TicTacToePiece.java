package ca.ucalgary.seng300.platformcore.game.tictactoe;


import ca.ucalgary.seng300.platformcore.game.Piece;

public enum TicTacToePiece implements Piece {
    X,
    O,
    EMPTY;

    @Override
    public char getSymbol() {
        switch (this) {
            case X -> {
                return 'X';
            }
            case O -> {
                return 'Y';
            }
            case EMPTY ->  {
                return ' ';
            }
            default -> {
                throw new RuntimeException("Unexpected error occurred");
            }
        }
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
