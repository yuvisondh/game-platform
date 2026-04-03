package ca.ucalgary.seng300.platformcore.game;

public interface Piece {
    @Override
    public String toString();
    char getSymbol();

    boolean isEmpty();
    Piece opposite();
}
