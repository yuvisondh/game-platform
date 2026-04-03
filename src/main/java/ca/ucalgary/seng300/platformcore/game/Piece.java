package ca.ucalgary.seng300.platformcore.game;

public interface Piece {
    char getSymbol();

    boolean isEmpty();
    Piece opposite();
}
