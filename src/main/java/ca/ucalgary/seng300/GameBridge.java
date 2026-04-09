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
import ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToeMove;
import ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToePiece;
import ca.ucalgary.seng300.validation.account.records.UserID;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import javafx.concurrent.Worker;
import netscape.javascript.JSObject;

public class GameBridge extends BridgeBase {
    private final GameHandler gameHandler;
    private final Logger logger = Logging.getLogger("GameBridge");

    private UserID myId;
    private Player[] players;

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
        this.players = players;
        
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

                if (moveData instanceof TicTacToeMove) {
                    logger.info("Received move: " + moveData.toString() + ", result: " + result.isAccepted());
                    handleTicTacToeMove((TicTacToeMove) moveData, result);
                } else {
                    logger.info("Received move, result accepted: " + result.isAccepted());
                    logger.info("Move data: " + moveData.toString());
                }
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

        gameHandler.setOnChat(chat -> {
            Platform.runLater(() -> {
                if (chat.userChat().equals(myId)) {
                    String command = String.format("onSuccessChat(%s);", js(chat.message()));
                    System.out.println("Executing command: " + command);
                    engine.executeScript(command);
                    return;
                }
                String username = null;
                for (Player player : players) {
                    if (player.getID().equals(chat.userChat())) {
                        username = player.getUsername();
                        break;
                    }
                }
                String command = String.format("receiveMessage(%s, %s);", js(username), js(chat.message()));
                System.out.println("Executing command: " + command);
                engine.executeScript(command);
            });
        });

        gameHandler.setOnError(err -> {
            Platform.runLater(() -> {
                logger.warning("Game error: " + err.message());
                showError(err.message());
            });
        });
    }

    public void sendMessage(String message) {
        gameHandler.sendChat(message);
    }

    private void handleTicTacToeMove(TicTacToeMove moveData, MoveResult result) {
        int row = moveData.getPos().row;
        int col = moveData.getPos().column;
        
        int index = row * 3 + col;
        
        String commandApply = String.format("applyMove(%d);", index);
        System.out.println("Executing command: " + commandApply);
        engine.executeScript(commandApply);

        if (result.hasWinner()) {
            UserID winnerId = result.getWinnerID();
            String winnerName = null;
            for (Player player : players) {
                if (player.getID().equals(winnerId)) {
                    winnerName = player.getUsername();
                    break;
                }
            }
            
            String command = String.format("onWinDetected(%s);", js(winnerName));
            System.out.println("Executing command: " + command);
            engine.executeScript(command);
            System.out.println("Navigating to results.html");
            Platform.runLater(() -> navigateTo("results.html"));
        } else if (result.isDraw()) {
            String command = "onDrawDetected()";
            System.out.println("Executing command: " + command);
            engine.executeScript(command);
            Platform.runLater(() -> navigateTo("results.html"));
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
        try {
            GameMove move = new GameMove(
                new GridSpace(row, col)
            );
            logger.info("Playing move at row " + row + ", column " + col);
            gameHandler.playMove(move);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Move failed.");
        }
    }

    public void quitGame() {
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
