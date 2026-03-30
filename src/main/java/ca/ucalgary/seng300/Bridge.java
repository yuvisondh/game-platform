// Bridge Between JS and Java
package ca.ucalgary.seng300;

import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

public class Bridge {
    private WebEngine engine;

    public Bridge(WebEngine engine) {
        this.engine = engine;
    }

    // expose bridge to JavaScript
    public void attachBridge() {
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("bridge", this);
            }
        });
    }

    // Called from JavaScript
    public void navigateTo(String page) {
        String url = getClass().getResource("/ca/ucalgary/seng300/views/" + page).toExternalForm();
        Platform.runLater(() -> engine.load(url));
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
        engine.executeScript("applyMove(" + (row * 3 + column) + ")");
        // if invalid:
        // engine.executeScript("onInvalidMove('reason')");
    }

    public void validateWinState(String gameType, String gameState) {
        // call validation logic here
        // if win: engine.executeScript("onWinDetected('username')");
        // if draw: engine.executeScript("onDrawDetected()");
    }


    public void renderLoginUI() {
        navigateTo("login-signup.html");
    }

    public void renderManageProfileUI() {
        navigateTo("ManageProfile.html");
    }

    public void onLogin(String username, String password) {
        System.out.println("Login clicked");
        System.out.println("Username: " + username);

        // authController.login(username, password);
    }

    public void onCreateAccount(String username, String password, String confirmPassword) {
        System.out.println("Create Account clicked");
        System.out.println("Username: " + username);

        // authController.createAccount(username, password, confirmPassword);
    }

    public void onSaveProfile(String username, String email,
                              String currentPassword, String newPassword, String confirmPassword) {
        System.out.println("Save Profile clicked");
        System.out.println("Username: " + username);
        System.out.println("Email: " + email);

        // profileController.updateProfile(username, email, currentPassword, newPassword, confirmPassword);
    }
}