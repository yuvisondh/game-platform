/* package ca.ucalgary.seng300.validation.gamevalidation;

import java.util.HashMap;

public class Game {

    private GameState gameState;

    public GameState setGameState(GameState gameState) {
        this.gameState = gameState;
        return this.gameState;

    }

    public GameState getGameState() {
        return this.gameState;

    }
    public GameState changeGameState(GameStateUpdate gameStateUpdate) {
    // called by PC to execute state change after validation
        if (gameStateUpdate != null) {
            GamePiece[][] board = gameState.getGameBoard();
            board[gameStateUpdate.getModifiedSpace().getRow()][gameStateUpdate.getModifiedSpace().getRow()] = gameStateUpdate.getNewPiece();
        }
        return this.gameState;

    }
}
*/