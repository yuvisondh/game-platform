package ca.ucalgary.seng300;

import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class GameBridge {
    private final WebEngine engine;
    public GameBridge(WebEngine engine) {
        this.engine = engine;
    }

    WebView webView = new WebView();
    /* Send Game Data grid, playerID */
    public boolean sendData(int[][] grid, int playerID) {
        boolean success = true;

        // TODO: send to server
        return false;
    }


    public void validateMove(String gameType, String gameState,
                             int row, int column,
                             String playerIds, String currentTurnId) {
        engine.executeScript("applyMove(" + (row * 3 + column) + ")");
    }

    public void receiveMove(String gameType, String gameState,
                            int row, int column,
                            String playerIds, String currentTurnId) {
        // TODO: Send move to platform core

    }

    public void validateWinState(String gameType, String gameState) {
        // TODO: hook real win validation here
    }

}