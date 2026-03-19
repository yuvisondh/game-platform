package ca.ucalgary.seng300.validation.gamevalidation;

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
    //TODO called by PC to execute state change after validation
        return null;

    }
}
