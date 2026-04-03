package ca.ucalgary.seng300.platformcore.game;

public interface Piece {
    boolean isEmpty();
    Piece opposite();

    @Override
    public String toString();
}
