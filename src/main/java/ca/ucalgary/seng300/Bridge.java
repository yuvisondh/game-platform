// Bridge Between JS and Java
package ca.ucalgary.seng300;

import javafx.scene.web.WebEngine;

public class Bridge {
    private WebEngine engine;

    public Bridge(WebEngine engine) {
        this.engine = engine;
    }

    // Called from JavaScript
    public void navigateTo(String page) {
        String url = getClass().getResource("/ca/ucalgary/seng300/views/" + page).toExternalForm();
        javafx.application.Platform.runLater(() -> engine.load(url));
    }

    // Called from JavaScript
    public void log(String message) {
        System.out.println("[JS]: " + message);
    }

    public void sendUsernames(String u1, String u2) {
        engine.executeScript("startGame('" + u1 + "', '" + u2 + "')");
    }

    public void validateMove(String gameType, String gameState,
                             int row, int column,
                             String playerIds, String currentTurnId) {
        // call validations logic here
        boolean validate; // = call validation function here
        engine.executeScript("applyMove(" + (row * 3 + column) + ")");
        // if invalid:
        // engine.executeScript("onInvalidMove('reason')");
    }

    public void validateWinState(String gameType, String gameState) {
        // call validation logic here
        // if win: engine.executeScript("onWinDetected('username')");
        // if draw: engine.executeScript("onDrawDetected()");
    }

    /* Calls Offering Draw Validation and PC logic */
    public void offerDraw(String gameType, String gameState, String player) {
        System.out.println("Opponent is offering Draw");
    }
    /* Calls resign PC and Validation Logic */
    public void resign(String gameType, String player) {

    }

}

