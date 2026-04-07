package ca.ucalgary.seng300;

import ca.ucalgary.seng300.network.Client;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

public class PostGameResultsBridge extends BridgeBase {
    private Client client;

    public PostGameResultsBridge(WebEngine engine, Client client) {
        super(engine);
        this.client = client;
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
