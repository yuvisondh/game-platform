package ca.ucalgary.seng300;

import java.util.HashMap;
import java.util.logging.Logger;

import ca.ucalgary.seng300.logger.Logging;
import ca.ucalgary.seng300.network.Client;
import ca.ucalgary.seng300.network.handler.client.GameHandler;
import ca.ucalgary.seng300.network.handler.client.ProfileHandler;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.game.GameAbstract;
import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.GridSpace;
import ca.ucalgary.seng300.platformcore.game.MoveResult;
import ca.ucalgary.seng300.platformcore.game.Piece;
import ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToeGame;
import ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToePiece;
import ca.ucalgary.seng300.validation.account.records.UserID;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import javafx.concurrent.Worker;
import netscape.javascript.JSObject;

public class GameBridge extends BridgeBase {
    private final GameHandler gameHandler;
    private final Logger logger = Logging.getLogger("GameBridge");

    private int gameId;
    private UserID myId;

    public GameBridge(WebEngine engine, Client client) {
        super(engine);
        this.gameHandler = client.router.getHandler(GameHandler.class);
        setUpHandlers();
    }

    public void setMyId(UserID id) {
        this.myId = id;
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
        setUpGameHandler();
    }
    
    public void onStart() {
        gameHandler.requestState();
    }

    private void handleTicTacToe(TicTacToeGame game){
        HashMap<UserID, TicTacToePiece> playerPieceMapping = game.getPlayerPieceMapping();
        Player[] players = game.getPlayers();
        
        String playerOneName = players[0].getUsername();
        String playerTwoName = players[1].getUsername();

        UserID playerOneId = players[0].getID();
        UserID playerTwoId = players[1].getID();

        int playerOneElo = players[0].getGameStats(game.getGameType()).getEloRating();
        int playerTwoElo = players[1].getGameStats(game.getGameType()).getEloRating();

        TicTacToePiece playerOnePiece = playerPieceMapping.get(playerOneId);
        if (playerOnePiece == TicTacToePiece.X) {
            startGame(
                playerOneName, 
                playerTwoName, 
                playerOneId.id(),
                playerTwoId.id(),
                playerOneElo,
                playerTwoElo,
                myId.id()
            );
        } else {
            startGame(
                playerTwoName, 
                playerOneName, 
                playerTwoId.id(), 
                playerOneId.id(),
                playerTwoElo,
                playerOneElo,
                myId.id()
            );
        }
    }

    private void setUpGameHandler(){
        gameHandler.setOnMove(move -> {
            Platform.runLater(() -> {
                GameMove moveData = move.move();
                MoveResult result = move.result();

                handleMoveResult(moveData, result);
            });
        });

        gameHandler.setOnState(state -> {
            Platform.runLater(() -> {
                GameAbstract<?> game = state.game();
                if (game.getGameType() == GameType.TICTACTOE) {
                    handleTicTacToe((TicTacToeGame) game);
                }
            });
        });

        gameHandler.setOnError(err -> {
            Platform.runLater(() -> {
                logger.warning("Game error: " + err.message());
                showError(err.message());
            });
        });
    }

    public void attachToGame(int gameId) {
        this.gameId = gameId;
    }

    private void handleMoveResult(GameMove moveData, MoveResult result) {
        int row = moveData.getPos().row;
        int col = moveData.getPos().column;
        
        // Piece info is populated by the server in the moveData object
        String pieceStr = moveData.getServerAssignedPiece().toString();
        String oppositePieceStr = moveData.getServerAssignedPiece().opposite().toString();

        engine.executeScript(
            "applyMove(" + row + "," + col + "," + js(pieceStr) + ");"
        );

        engine.executeScript(
            "setCurrentTurn(" + js(oppositePieceStr) + ");"
        );

        if (result.hasWinner()) {
            engine.executeScript("showWinner(" + js(pieceStr) + ");");
            engine.executeScript("lockBoard();");
        } else if (result.isDraw()) {
            engine.executeScript("showDraw();");
            engine.executeScript("lockBoard();");
        }
    }

    public void startGame(
        String usernameX, 
        String usernameO, 
        String idX, 
        String idO,
        int eloX,
        int eloO,
        String myId
    ) {
        Platform.runLater(() -> {
            String command = String.format("startGame(%s, %s, %s, %s, %d, %d, %s);",
                js(usernameX), js(usernameO), js(idX), js(idO), eloX, eloO, js(myId)
            );

            System.out.println("Executing command: " + command);
            engine.executeScript(command);
        });
    }

    public void connect4DropInColumn(int column) {
        if (!isAttached()) {
            showError("Game is not ready.");
            return;
        }
        try {
            GameMove move = new GameMove(
                new GridSpace(0, column)
            );
            gameHandler.playMove(move);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Move failed.");
        }
    }

    public void ticTacToePlace(int row, int col) {
        if (!isAttached()) {
            showError("Game is not ready.");
            return;
        }
        try {
            GameMove move = new GameMove(
                new GridSpace(row, col)
            );
            gameHandler.playMove(move);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Move failed.");
        }
    }

    public void quitGame() {
        if (!isAttached()) {
            showError("Game is not ready.");
            return;
        }
        try {
            GameMove quitMove = new GameMove(
                new GridSpace(-1, -1)
            );
            gameHandler.playMove(quitMove);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Quit failed.");
        }
    }

    private boolean isAttached() {
        return gameId != 0;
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
