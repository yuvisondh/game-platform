package ca.ucalgary.seng300.platformcore.game;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.gamevalidation.GameValidation;
import ca.ucalgary.seng300.validation.gamevalidation.results.WinValidationResult;

import java.io.Serializable;
import java.util.HashMap;

public abstract class GameAbstract<P extends Piece> implements Serializable {
    private final GameType gameType;
    private final int rowSize;
    private final int colSize;
    protected final Board board;
    protected final Player[] players;
    protected final HashMap<UserID, P> playerPieceMapping = new HashMap<>();
    protected final GameValidation validator = new GameValidation();
    protected GameStatus status;
    protected Player currentPlayer;
    protected GameState gameState;
    protected String lastMoveError;

    protected GameAbstract(GameType gameType, int rowSize, int colSize, Player p1, Player p2) {
        this.gameType = gameType;
        this.rowSize = rowSize;
        this.colSize = colSize;
        this.players = new Player[]{p1, p2};
        this.board = new Board(rowSize, colSize);
        this.status = GameStatus.ONGOING;
        this.currentPlayer = p1;
    }

    public int getColSize() { return colSize; }
    public int getRowSize() { return rowSize; }
    public GameType getGameType() { return gameType; }
    public GameStatus getStatus() { return status; }
    public Player getCurrentPlayer() { return currentPlayer; }

    public HashMap<UserID, P> getPlayerPieceMapping() { return playerPieceMapping; }

    public Player[] getPlayers() { return players; }

    public abstract MoveResult makeMove(GameMove move, Player player);

    public Player getNextPlayer() {
        return (currentPlayer == players[0]) ? players[1] : players[0];
    }

    public Player hasWin() {
        if (status == GameStatus.PLAYER_ONE_WON) return players[0];
        if (status == GameStatus.PLAYER_TWO_WON) return players[1];
        return null;
    }

    protected void switchPlayer() {
        currentPlayer = getNextPlayer();
    }

    protected Piece currentPlayerPiece() {
        return playerPieceMapping.get(currentPlayer.getID());
    }

    protected void clear() {
        for (int r = 0; r < rowSize; r++) {
            for (int c = 0; c < colSize; c++) {
                board.updateCell(r, c, null);
            }
        }
    }

    protected boolean isBoardFull() {
        for (int r = 0; r < rowSize; r++) {
            for (int c = 0; c < colSize; c++) {
                if (board.getCellPiece(r, c) == null) return false;
            }
        }
        return true;
    }

    protected void updateState() {
        gameState = createGameState();
        WinValidationResult winResult = validator.validateWin(gameState, playerPieceMapping);
        if (winResult.hasWinner()) {
            status = (currentPlayer == players[0]) ? GameStatus.PLAYER_ONE_WON : GameStatus.PLAYER_TWO_WON;
            return;
        }
        if (isBoardFull()) {
            status = GameStatus.DRAW;
            return;
        }
        status = GameStatus.ONGOING;
        switchPlayer();
    }

    protected Piece[][] copyBoard() {
        Piece[][] copy = new Piece[rowSize][colSize];
        for (int r = 0; r < rowSize; r++) {
            for (int c = 0; c < colSize; c++) {
                copy[r][c] = board.getCellPiece(r, c);
            }
        }
        return copy;
    }

    protected GameState createGameState() {
        return new GameState(
            gameType,
            new UserID[]{players[0].getID(), players[1].getID()},
            playerPieceMapping,
            copyBoard()
        );
    }
}
