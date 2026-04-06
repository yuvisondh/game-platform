package ca.ucalgary.seng300.platformcore.game.tictactoe;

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

public class TicTacToeGame extends Game {
    private static final int DEFAULT_ROWS = 3;
    private static final int DEFAULT_COLS = 3;
    private static final int QUIT_COORDINATE = -1;

    private final HashMap<UserID, TicTacToePiece> playerPieceMapping = new HashMap<>();
    private final GameValidation validator = new GameValidation();
    private final GameType gameType = GameType.TICTACTOE;

    private TicTacToeState state;
    private Player currentPlayer;
    private GameState gameState;
    private String lastMoveError;

    public TicTacToeGame(int rowSize, int colSize, Player p1, Player p2) {
        super(
            GameType.TICTACTOE,
            rowSize < 1 ? DEFAULT_ROWS : rowSize,
            colSize < 1 ? DEFAULT_COLS : colSize,
            p1,
            p2
        );

        clear();
        state = TicTacToeState.ONGOING;
        currentPlayer = p1;

        playerPieceMapping.put(p1.getID(), TicTacToePiece.X);
        playerPieceMapping.put(p2.getID(), TicTacToePiece.O);

        gameState = createGameState();
    }

    @Override
    public TicTacToeResult makeMove(GameMove move, Player player) {
        if (player == null || !player.equals(currentPlayer)) {
            UserID playerID = player == null ? currentPlayer.getID() : player.getID();
            return new TicTacToeResult(QUIT_COORDINATE, QUIT_COORDINATE, playerID, "It's not your turn!");
        }

        if (move == null || move.getDestination() == null) {
            return new TicTacToeResult(QUIT_COORDINATE, QUIT_COORDINATE, player.getID(), "Missing move data");
        }

        TicTacToeMove ticTacToeMove = new TicTacToeMove(
            move.getDestination().row,
            move.getDestination().column,
            player.getID().id()
        );

        return makeMove(ticTacToeMove);
    }

    public TicTacToeResult makeMove(TicTacToeMove move) {
        if (move == null) {
            return new TicTacToeResult(
                QUIT_COORDINATE,
                QUIT_COORDINATE,
                currentPlayer.getID(),
                "Missing move data"
            );
        }

        if (move.getRow() == QUIT_COORDINATE) {
            return quit();
        }

        Player movingPlayer = currentPlayer;
        if (handleMove(move.getRow(), move.getCol())) {
            if (hasWin() == null) {
                //valid move with no winner
                return new TicTacToeResult(move.getRow(), move.getCol(), movingPlayer.getID());
            }

            //valid move & a winner
            return finish(movingPlayer);
        }

        //invalid move
        return new TicTacToeResult(move.getRow(), move.getCol(), movingPlayer.getID(), lastMoveError);
    }

    private boolean handleMove(int row, int col) {
        GameMove validationMove = createValidationMove(row, col);
        MoveValidationResult validationResult = validator.validateMove(
            gameType,
            gameState,
            currentPlayer.getID(),
            validationMove
        );

        if (!validationResult.isValid()) {
            lastMoveError = validationResult.getMessage();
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
                state = TicTacToeState.X_WON;
            } else {
                state = TicTacToeState.O_WON;
            }
            return;
        }

        if (isBoardFull()) {
            state = TicTacToeState.DRAW;
            return;
        }

        state = TicTacToeState.ONGOING;
        switchPlayer();
    }

    private TicTacToePiece[][] copyBoard() {
        int rowCount = getRowSize();
        int colCount = getColSize();
        TicTacToePiece[][] copy = new TicTacToePiece[rowCount][colCount]; //renamed from board to copy

        for (int row = 0; row < rowCount; row++) {
            for (int col = 0; col < colCount; col++) {
                copy[row][col] = (TicTacToePiece) board.getCellPiece(row, col);
            }
        }

        return copy;
    }

    private void clear() {
        for (int row = 0; row < getRowSize(); row++) {
            for (int col = 0; col < getColSize(); col++) {
                board.updateCell(row, col, TicTacToePiece.EMPTY);
            }
        }
    }

    public TicTacToeResult quit() {
        Player winner = getNextPlayer();
        Player loser = currentPlayer;

        state = TicTacToeState.QUIT;
        clear();
        return new TicTacToeResult(QUIT_COORDINATE, QUIT_COORDINATE, loser.getID(), winner.getID(), loser.getID());
    }

    private TicTacToeResult finish(Player winner) {
        Player loser = winner == players[0] ? players[1] : players[0];
        return new TicTacToeResult(QUIT_COORDINATE, QUIT_COORDINATE, winner.getID(), winner.getID(), loser.getID());
    }

    public Player hasWin() {
        if (state == TicTacToeState.X_WON) {
            return players[0];
        }

        if (state == TicTacToeState.O_WON) {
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

    private boolean isBoardFull() {
        for (int row = 0; row < getRowSize(); row++) {
            for (int col = 0; col < getColSize(); col++) {
                if (board.getCellPiece(row, col).isEmpty()) {
                    return false;
                }
            }
        }

        return true;
    }

    private GameMove createValidationMove(int row, int col) {
        GridSpace destination = new GridSpace(row, col);
        GridSpace origin = new GridSpace(0, 0);
        return new GameMove(
            currentPlayer.getID(),
            destination,
            origin,
            playerPieceMapping.get(currentPlayer.getID())
        );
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
