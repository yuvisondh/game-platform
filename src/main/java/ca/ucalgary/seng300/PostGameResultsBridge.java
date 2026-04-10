package ca.ucalgary.seng300;

import ca.ucalgary.seng300.network.Client;
import ca.ucalgary.seng300.network.handler.client.LobbyHandler;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

/**
 * Wires the post-game HTML page to the shared {@link LobbyHandler} so rematch
 * and navigation requests reach the server.
 */
public class PostGameResultsBridge extends BridgeBase {
    private final LobbyHandler lobbyHandler;

    public PostGameResultsBridge(WebEngine engine, Client client) {
        super(engine);
        if (client != null) {
            this.lobbyHandler = client.router.getHandler(LobbyHandler.class);
            setUpHandlers();
        } else {
            this.lobbyHandler = null;
        }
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
            // all players voted rematch — host can start again from waiting room when that flow exists
        });

        lobbyHandler.setOnReturnedLobby(res -> {
            Platform.runLater(() -> navigateTo("waitingRoom.html"));
        });

        lobbyHandler.setOnReturnedDashboard(res -> {
            Platform.runLater(() -> navigateTo("dashboard.html"));
        });
    }

    public void rematch() {
        if (lobbyHandler == null) {
            return;
        }
        lobbyHandler.requestRematch();
    }

    public void returnToLobby() {
        if (lobbyHandler == null) {
            return;
        }
        lobbyHandler.returnToLobby();
    }

    public void returnToDashboard() {
        if (lobbyHandler == null) {
            return;
        }
        lobbyHandler.returnToDashboard();
    }
}
