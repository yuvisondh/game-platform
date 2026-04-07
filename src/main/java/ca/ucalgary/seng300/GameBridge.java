package ca.ucalgary.seng300;

import java.util.logging.Logger;

import ca.ucalgary.seng300.logger.Logging;
import ca.ucalgary.seng300.network.Client;
import ca.ucalgary.seng300.network.handler.client.GameHandler;
import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.MoveResult;
import ca.ucalgary.seng300.platformcore.game.connectfour.ConnectFourMove;
import ca.ucalgary.seng300.validation.account.records.UserID;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import javafx.concurrent.Worker;
import netscape.javascript.JSObject;

public class GameBridge extends BridgeBase {
    private final GameHandler gameHandler;
    private final Logger logger = Logging.getLogger("GameBridge");

    private int gameId;
    private String localPlayerId;

    public GameBridge(WebEngine engine, Client client) {
        super(engine);
        this.gameHandler = client.router.getHandler(GameHandler.class);
        setUpHandlers();
    }

    public void attachBridge() {
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("GameBridge", this);
            }
        });
    }

    private void setUpHandlers() {
        gameHandler.setOnMove(move -> {
            Platform.runLater(() -> {
                UserID playerMoved = move.playerMove();
                UserID nextPlayer = move.newCurrentPlayer();
                GameMove moveData = move.move();
                MoveResult result = move.result();

                // If it reached then that means the move was valid and we can apply it to the board
                if (moveData instanceof ConnectFourMove) {
                    connectFourSuccess((ConnectFourMove) moveData, result, playerMoved, nextPlayer);
                } else {
                    logger.warning("Received move for unsupported game type.");
                }
            });
        });

        gameHandler.setOnError(err -> {
            Platform.runLater(() -> {
                logger.warning("Game error: " + err.message());
            });
        });
    }

    public void connectFourSuccess(
        ConnectFourMove moveData,
        MoveResult result,
        UserID playerMoved,
        UserID nextPlayer
    ) {
        engine.executeScript(
                "applyMove(" +
                        moveData.getRow() + "," +
                        moveData.getCol() + "," +
                        js(moveData.getPiece().toString()) +
                        ");"
        );

        engine.executeScript(
                "setCurrentTurn(" + js(result.nextPlayerColor()) + ");"
        );

        if (result.win()) {
            engine.executeScript(
                    "showWinner(" + js(result.playerColor()) + ");"
            );
            engine.executeScript("lockBoard();");
        } else if (result.draw()) {
            engine.executeScript("showDraw();");
            engine.executeScript("lockBoard();");
        }
    
    }

    /**
     * Called by platform core once this client has been assigned to a game.
     */
    public void attachToGame(int gameId, String localPlayerId) {
        this.gameId = gameId;
        this.localPlayerId = localPlayerId;
    }

    public void receiveMove(String gameType, String gameState,
                            int row, int column,
                            String playerIds, String currentTurnId) {
        // TODO: Get updated move from other player from platform core to render
    }

    public void validateWinState(String gameType, String gameState) {
        // TODO: hook real win validation here
    }
    /* Send Move to Platform core */
    public void sendGameMove(String gameType, int[][] grid, int row, int column, String playerID) {
        boolean handler = false; // get
        if (handler) {
            engine.executeScript("applyMove(" + (row * 3 + column) + ")");
        }
    }

    /**
     * Called by platform core when both players are present and gameplay can begin.
     */
    public void startGame(String playerOneName, String playerTwoName, String currentTurnColor) {
        Platform.runLater(() -> {
            engine.executeScript(
                    "startGame(" +
                            js(playerOneName) + "," +
                            js(playerTwoName) + "," +
                            js(currentTurnColor) +
                            ");"
            );
        });
    }

    /**
     * Called by JavaScript when the local player clicks a column in a connect4 game.
     */
    public void connect4DropInColumn(int column) {
        if (!isAttached()) {
            showError("Game is not ready.");
            return;
        }

        try {

        } catch (Exception e) {
            e.printStackTrace();
            showError("Move failed.");
        }
    }

    /**
     * Called by JavaScript when the local player clicks a column in a tic tac game.
     * BILAL PUT TIC TAC MAKE MOVE FUNCTION HERE!!!
     */

    /**
     * Called by JavaScript when the local player quits an active game.
     */
    public void quitGame() {
        if (!isAttached()) {
            showError("Game is not ready.");
            return;
        }

        try {
            QuitResult result = gameService.quitGame(gameId, localPlayerId);

            if (result == null) {
                showError("Quit failed.");
                return;
            }

            if (!result.success()) {
                showError(result.message());
                return;
            }

            Platform.runLater(() -> {
                if (result.gameEnded()) {
                    engine.executeScript(
                            "showWinner(" + js(result.winnerColor()) + ");"
                    );
                    engine.executeScript("lockBoard();");
                    engine.executeScript(
                            "showError(" + js("You resigned the game.") + ");"
                    );
                } else {
                    engine.executeScript("returnToLobby();");
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showError("Quit failed.");
        }
    }

    private boolean isAttached() {
        return gameId != 0 && localPlayerId != null;
    }

    private void showError(String message) {
        Platform.runLater(() ->
                engine.executeScript("showError(" + js(message) + ");")
        );
    }

    private String js(String value) {
        if (value == null) {
            return "null";
        }
        return "'" + value
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\n", "\\n")
                .replace("\r", "") + "'";
    }
}
