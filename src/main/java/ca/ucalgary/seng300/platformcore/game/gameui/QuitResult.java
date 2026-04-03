package ca.ucalgary.seng300.platformcore.game.gameui;

public record QuitResult(
        boolean success,
        String message,
        boolean gameEnded,
        String winnerColor
) {}