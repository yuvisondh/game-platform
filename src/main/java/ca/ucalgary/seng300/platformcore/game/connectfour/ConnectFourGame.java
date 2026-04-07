package ca.ucalgary.seng300.platformcore.game.connectfour;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.game.Game;
import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.GameState;
import ca.ucalgary.seng300.platformcore.game.GridSpace;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.gamevalidation.GameValidation;
import ca.ucalgary.seng300.validation.gamevalidation.results.MoveValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.results.WinValidationResult;

import java.util.HashMap;

public class ConnectFourGame extends Game {
    private static final int DEFAULT_ROWS = 6;
    private static final int DEFAULT_COLS = 7;
    private static final int QUIT_COLUMN = -1;

    private final HashMap<UserID, ConnectFourPiece> playerPieceMapping = new HashMap<>();
    private final GameValidation validator = new GameValidation();
    private final GameType gameType = GameType.CONNECTFOUR;

    private ConnectFourState state;
    private Player currentPlayer;
    private GameState gameState;
    private String lastMoveError;

    public ConnectFourGame(int rowSize, int colSize, Player p1, Player p2) {
        super(
            GameType.CONNECTFOUR,
            rowSize < 1 ? DEFAULT_ROWS : rowSize,
            colSize < 1 ? DEFAULT_COLS : colSize,
            p1,
            p2
        );

        clear();
        state = ConnectFourState.ONGOING;
        currentPlayer = p1;

        playerPieceMapping.put(p1.getID(), ConnectFourPiece.RED);
        playerPieceMapping.put(p2.getID(), ConnectFourPiece.YELLOW);

        gameState = createGameState();
    }

    @Override
    public ConnectFourResult makeMove(GameMove move, Player player) {
        if (player == null || !player.equals(currentPlayer)) {
            UserID playerID = player == null ? currentPlayer.getID() : player.getID();
            return new ConnectFourResult(QUIT_COLUMN, playerID, "It's not your turn!");
        }

        if (move == null || move.getDestination() == null) {
            return new ConnectFourResult(QUIT_COLUMN, player.getID(), "Missing move data");
        }

        ConnectFourMove connectFourMove = new ConnectFourMove(
            move.getDestination(),
            player.getID(),
            playerPieceMapping.get(player.getID())
        );

        return makeMove(connectFourMove);
    }

    public ConnectFourResult makeMove(ConnectFourMove move) {
        if (move == null) {
            return new ConnectFourResult(QUIT_COLUMN, currentPlayer.getID(), "Missing move data");
        }

        if (move.getDestination().column == QUIT_COLUMN) {
            return quit();
        }

        Player movingPlayer = currentPlayer;
        if (handleMove(move)) {
            if (hasWin() == null) {
                return new ConnectFourResult(move.getDestination().column, movingPlayer.getID());
            }
            return finish(move.getDestination().column, movingPlayer);
        }

        return new ConnectFourResult(move.getDestination().column, movingPlayer.getID(), lastMoveError);
    }

    private boolean handleMove(ConnectFourMove move) {
        int col = move.getDestination().column;
        int row = findDropRow(col);
        int validationRow = row >= 0 ? row : 0;

        move.setRow(validationRow);
        move.setDestinationPiece(playerPieceMapping.get(currentPlayer.getID()));

        GameMove validationMove = createValidationMove(validationRow, col);
        MoveValidationResult validationResult = validator.validateMove(
            gameType,
            gameState,
            currentPlayer.getID(),
            validationMove
        );

        if (!validationResult.isValid() || row < 0) {
            lastMoveError = validationResult.isValid() ? "This column is full" : validationResult.getMessage();
            return false;
        }

        board.updateCell(row, col, playerPieceMapping.get(currentPlayer.getID()));
        updateState();
        return true;
    }

    private void updateState() {
        gameState = createGameState();

        WinValidationResult winResult = validator.validateWin(gameState, playerPieceMapping);
        if (winResult.hasWinner()) {
            if (currentPlayer == players[0]) {
                state = ConnectFourState.RED_WON;
            } else {
                state = ConnectFourState.YELLOW_WON;
            }
            return;
        }

        if (isBoardFull()) {
            state = ConnectFourState.DRAW;
            return;
        }

        state = ConnectFourState.ONGOING;
        switchPlayer();
    }

    private void clear() {
        for (int row = 0; row < getRowSize(); row++) {
            for (int col = 0; col < getColSize(); col++) {
                board.updateCell(row, col, ConnectFourPiece.EMPTY);
            }
        }
    }

    public ConnectFourResult quit() {
        Player winner = getNextPlayer();
        Player loser = currentPlayer;

        state = ConnectFourState.QUIT;
        clear();

        return new ConnectFourResult(QUIT_COLUMN, loser.getID(), winner.getID(), loser.getID());
    }

    private ConnectFourResult finish(int col, Player winner) {
        Player loser = winner == players[0] ? players[1] : players[0];
        return new ConnectFourResult(col, winner.getID(), winner.getID(), loser.getID());
    }

    public Player hasWin() {
        if (state == ConnectFourState.RED_WON) {
            return players[0];
        }
        if (state == ConnectFourState.YELLOW_WON) {
            return players[1];
        }
        return null;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    @Override
    public Player getNextPlayer() {
        if (currentPlayer == players[0]) {
            return players[1];
        }
        return players[0];
    }

    private void switchPlayer() {
        currentPlayer = getNextPlayer();
    }

    private int findDropRow(int col) {
        if (col < 0 || col >= getColSize()) {
            return -1;
        }

        for (int row = getRowSize() - 1; row >= 0; row--) {
            if (board.getCellPiece(row, col).isEmpty()) {
                return row;
            }
        }
        return -1;
    }

    private boolean isBoardFull() {
        for (int col = 0; col < getColSize(); col++) {
            if (board.getCellPiece(0, col).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private ConnectFourMove createValidationMove(int row, int col) {
        GridSpace destination = new GridSpace(row, col);
        return new ConnectFourMove(
            destination,
            currentPlayer.getID(),
            playerPieceMapping.get(currentPlayer.getID())
        );
    }

    private ConnectFourPiece[][] copyBoard() {
        int rowCount = getRowSize();
        int colCount = getColSize();
        ConnectFourPiece[][] copy = new ConnectFourPiece[rowCount][colCount];

        for (int row = 0; row < rowCount; row++) {
            for (int col = 0; col < colCount; col++) {
                copy[row][col] = (ConnectFourPiece) board.getCellPiece(row, col);
            }
        }
        return copy;
    }

    private GameState createGameState() {
        return new GameState(
            gameType,
            new UserID[]{players[0].getID(), players[1].getID()},
            playerPieceMapping,
            copyBoard()
        );
    }
}
