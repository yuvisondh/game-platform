package ca.ucalgary.seng300.platformcore.game.gameui;

public record MoveResult(
        boolean success,
        String message,
        int row,
        int column,
        String playerColor,
        String nextPlayerColor,
        boolean win,
        boolean draw
) {}