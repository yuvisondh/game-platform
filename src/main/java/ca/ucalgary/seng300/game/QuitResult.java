package ca.ucalgary.seng300.game;

public record QuitResult(
        boolean success,
        String message,
        boolean gameEnded,
        String winnerColor
) {}