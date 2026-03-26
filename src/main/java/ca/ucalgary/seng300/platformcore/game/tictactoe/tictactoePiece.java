package main.java.ca.ucalgary.seng300.gamePC.tictactoe;

import main.java.ca.ucalgary.seng300.gamePC.Piece;

public enum tictactoePiece implements Piece {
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

}
