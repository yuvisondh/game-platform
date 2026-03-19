package ca.ucalgary.seng300.validation.gamevalidation;

import java.util.HashMap;

public class Game {

    private GameState gameState;

    public GameState setGameState(GameState gameState) {
        this.gameState = gameState;
        return gameState;

    }

    public GameState changeGameState(GameStateUpdate gameStateUpdate) {

        return null; // Placeholder / TODO

    }

    public GameState getGameState() {

        return null; // Placeholder / TODO

    }

}
