package ca.ucalgary.seng300;

import javafx.scene.web.WebEngine;

import ca.ucalgary.seng300.network.Client;

public class PostGameResultsBridge {

    private WebEngine engine;
    private Client client;

    public PostGameResultsBridge(WebEngine engine, Client client) {
        this.engine = engine;
        this.client = client;
    }

    // Called from JavaScript - handles navigation
    public void navigateTo(String page) {
        String url = getClass().getResource(
                "/ca/ucalgary/seng300/views/" + page
        ).toExternalForm();
        javafx.application.Platform.runLater(() -> engine.load(url));
    }

    // Called from JavaScript - handles rematch
    public void rematch() {
        // TODO: lobby.requestRematch(playerID)
        System.out.println("Rematch requested - stub");
    }

    // Called from JavaScript - handles return to lobby
    public void returnToLobby() {
        // TODO: lobby.returnLobby(playerID)
        // Then navigate to Timur's LobbyView
        System.out.println("Return to lobby - stub");
        navigateTo("index.html");
    }

    // Called from JavaScript - handles return to dashboard
    public void returnToDashboard() {
        // TODO: lobby.returnDashboard(playerID)
        // Then navigate to Sunny's DashboardView
        System.out.println("Return to dashboard - stub");
        navigateTo("index.html");
    }

    // Called from JavaScript - logs messages
    public void log(String message) {
        System.out.println("[JS]: " + message);
    }
}
