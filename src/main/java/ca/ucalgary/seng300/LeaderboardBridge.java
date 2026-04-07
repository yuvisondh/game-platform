package ca.ucalgary.seng300;

import ca.ucalgary.seng300.network.Client;
import ca.ucalgary.seng300.network.handler.client.LeaderboardHandler;
import ca.ucalgary.seng300.platformcore.GameType;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;


public class LeaderboardBridge extends BridgeBase {
    private LeaderboardHandler leaderboardHandler;
    public LeaderboardBridge(WebEngine engine, Client client) {
        super(engine);
        this.leaderboardHandler = client.router.getHandler(LeaderboardHandler.class);
        setUpHandlers();
    }

    public void attachBridge() {
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("bridge", this);
            }
        });
    }

    public void setUpHandlers() {
        setUpLeaderboard();
    }

    public void setUpLeaderboard() {
        leaderboardHandler.setOnGetLeaderboard(res -> {
            System.out.println(res.entries());
        });

        leaderboardHandler.setOnError(err -> {
            Platform.runLater(() -> {
                String msg = escapeJs(err.message());
                engine.executeScript("console.log('" + msg + "')");
            });
        });
    }

    public void getTTTLeaderboard() {
        leaderboardHandler.getLeaderboard(GameType.CONNECTFOUR, 10);
    }

    public void getC4Leaderboard() {
        leaderboardHandler.getLeaderboard(GameType.CONNECTFOUR, 10);
    }

    private String escapeJs(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}
