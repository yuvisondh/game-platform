package ca.ucalgary.seng300;

import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import ca.ucalgary.seng300.platformcore.game.gameui.GameService;
import ca.ucalgary.seng300.platformcore.game.gameui.QuitResult;
import ca.ucalgary.seng300.platformcore.game.gameui.MoveResult;

public class GameBridge extends BridgeBase {

    private final GameService gameService;
    private int gameId;
    private String localPlayerId;

    public GameBridge(WebEngine engine, GameService gameService) {
        super(engine);
        this.gameService = gameService;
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
            MoveResult result = gameService.makeMove(gameId, localPlayerId, column);

            if (result == null) {
                showError("Move failed.");
                return;
            }

            if (!result.success()) {
                showError(result.message());
                return;
            }

            Platform.runLater(() -> {
                engine.executeScript(
                        "applyMove(" +
                                result.row() + "," +
                                result.column() + "," +
                                js(result.playerColor()) +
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
            });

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