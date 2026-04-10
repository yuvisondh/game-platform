package ca.ucalgary.seng300;

import ca.ucalgary.seng300.network.Client;
import ca.ucalgary.seng300.network.handler.client.LobbyHandler;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

public class PostGameResultsBridge extends BridgeBase {
    private Client client;
    private final LobbyHandler lobbyHandler;

    public PostGameResultsBridge(WebEngine engine, Client client) {
        super(engine);
        this.client = client;
        this.lobbyHandler = new LobbyHandler();
        setUpHandlers();
    }

    // Called from JavaScript - handles navigation
    public void navigateTo(String page) {
        String url = getClass().getResource(
                "/ca/ucalgary/seng300/views/" + page
        ).toExternalForm();
        javafx.application.Platform.runLater(() -> engine.load(url));
    }

    public void attachBridge() {
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("pgrBridge", this);
            }
        });
    }

    private void setUpHandlers() {
        lobbyHandler.setOnRematchVote(res -> {
            Platform.runLater(() ->
                    engine.executeScript("onRematchVote('" + res.player().id() + "')")
            );
        });

        lobbyHandler.setOnAllReady(res -> {
            // all players voted rematch - LobbyBridge's onStart will handle navigation
        });

        lobbyHandler.setOnReturnedLobby(res -> {
            Platform.runLater(() -> navigateTo("waitingRoom.html"));
        });

        lobbyHandler.setOnReturnedDashboard(res -> {
            Platform.runLater(() -> navigateTo("dashboard.html"));
        });
    }

    public void rematch() {
        lobbyHandler.requestRematch();
    }

    public void returnToLobby() {
        lobbyHandler.returnToLobby();
    }

    public void returnToDashboard() {
        lobbyHandler.returnToDashboard();
    }
}
