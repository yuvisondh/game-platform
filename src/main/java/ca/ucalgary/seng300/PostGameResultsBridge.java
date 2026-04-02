package ca.ucalgary.seng300;

import javafx.scene.web.WebEngine;

public class PostGameResultsBridge extends BridgeBase {

    public PostGameResultsBridge(WebEngine engine) {
        super(engine);
    }

    // Called from JavaScript - handles rematch
    public void rematch() {
        // TODO: lobby.requestRematch(playerID)
        System.out.println("Rematch requested - stub");
    }

    // Called from JavaScript - handles return to lobby
    public void returnToLobby() {
        // TODO: lobby.returnLobby(playerID)
        System.out.println("Return to lobby - stub");
        navigateTo("lobby.html");
    }

    // Called from JavaScript - handles return to dashboard
    public void returnToDashboard() {
        // TODO: lobby.returnDashboard(playerID)
        System.out.println("Return to dashboard - stub");
        navigateTo("dashboard.html");
    }
}