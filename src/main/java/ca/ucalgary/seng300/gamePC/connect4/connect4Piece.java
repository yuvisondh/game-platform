package gamePC.connect4;

import gamePC.Piece;

public enum connect4Piece implements Piece {
    RED,
    YELLOW,
    EMPTY;

    @Override
    public char getSymbol() {
        switch (this) {
            case RED -> {
                return 'R';
            }
            case YELLOW -> {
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