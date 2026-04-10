package ca.ucalgary.seng300;

import ca.ucalgary.seng300.network.Client;
import ca.ucalgary.seng300.network.handler.client.LobbyHandler;
import ca.ucalgary.seng300.network.handler.client.MatchmakingHandler;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.LobbyID;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;


// this bridge joins the created lobby via LobbyHandler so the existing LobbyBridge onJoin flow takes over and navigates the
// player to the waiting room automaticallu.

public class MatchmakingBridge extends BridgeBase
{

    private final MatchmakingHandler matchmakingHandler;
    private final LobbyHandler lobbyHandler;

    // Kept so JS can call leaveQueue with the correct game type
    // even if it doesn't track which game it queued for
    private GameType currentQueuedGameType;

    public MatchmakingBridge(WebEngine engine, Client client)
    {
        super(engine);
        this.matchmakingHandler = client.router.getHandler(MatchmakingHandler.class);
        this.lobbyHandler       = client.router.getHandler(LobbyHandler.class);
        setUpHandlers();
    }

    public void attachBridge()
    {
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("matchmakingBridge", this);
            }
        });
    }

    private void setUpHandlers()
    {
        // Server confirmed the player is now in the queue — show a spinner / waiting UI
        matchmakingHandler.setOnQueued(res -> {
            Platform.runLater(() ->
                    engine.executeScript(
                            "if(typeof onMatchmakingQueued==='function') onMatchmakingQueued()"
                    )
            );
        });

        // Server found a match and already created the lobby.
        // Join the lobby through LobbyHandler so the existing onJoin flow in
        // LobbyBridge handles navigation to the waiting room.
        matchmakingHandler.setOnMatched(res -> {
            LobbyID lobbyId  = res.lobbyId();
            String opponentId = res.opponentId().id();

            Platform.runLater(() -> {
                // notify the UI that a match was found (optional — lets the page
                // show a "Match found!" toast before navigating)
                engine.executeScript(
                        "if(typeof onMatchFound==='function') onMatchFound('" + escapeJs(opponentId) + "')"
                );

                // join the already-created lobby — LobbyBridge.onJoin will fire
                // and navigate to the waiting room automatically
                lobbyHandler.joinLobby(lobbyId, "");
            });
        });

        // Server confirmed the player left the queue
        matchmakingHandler.setOnLeft(res -> {
            currentQueuedGameType = null;
            Platform.runLater(() ->
                    engine.executeScript(
                            "if(typeof onMatchmakingLeft==='function') onMatchmakingLeft()"
                    )
            );
        });

        // Something went wrong so surface the error to the UI
        matchmakingHandler.setOnError(err -> {
            Platform.runLater(() -> {
                String msg = escapeJs(err.message());
                engine.executeScript(
                        "if(typeof onMatchmakingError==='function') onMatchmakingError('" + msg + "')"
                );
            });
        });
    }


    // Join the matchmaking queue for the given game type string.
    public void joinQueue(String gameTypeStr) {
        try {
            GameType gameType = GameType.valueOf(gameTypeStr.toUpperCase());
            currentQueuedGameType = gameType;
            matchmakingHandler.joinQueue(gameType);
        } catch (IllegalArgumentException e) {
            Platform.runLater(() ->
                    engine.executeScript(
                            "if(typeof onMatchmakingError==='function') onMatchmakingError('Unknown game type: " + escapeJs(gameTypeStr) + "')"
                    )
            );
        }
    }

    // Leave the matchmaking queue for the given game type string.
    public void leaveQueue(String gameTypeStr) {
        GameType gameType = null;
        try {
            if (gameTypeStr != null && !gameTypeStr.isBlank()) {
                gameType = GameType.valueOf(gameTypeStr.toUpperCase());
            }
        } catch (IllegalArgumentException ignored) {}

        if (gameType == null) {
            gameType = currentQueuedGameType;
        }
        if (gameType == null) {
            return;
        }
        matchmakingHandler.leaveQueue(gameType);
        currentQueuedGameType = null;
    }

    // Leave using the last queued game type — convenience for JS pages that
    public void leaveCurrentQueue() {
        if (currentQueuedGameType != null) {
            matchmakingHandler.leaveQueue(currentQueuedGameType);
            currentQueuedGameType = null;
        }
    }

    private String escapeJs(String value) {
        if (value == null) return "";
        return value
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}