package ca.ucalgary.seng300.platformcore.game.connect4;

import ca.ucalgary.seng300.network.handler.server.GameHandler;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Game;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.game.Piece;

import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.gamevalidation.GameValidation;
import ca.ucalgary.seng300.validation.gamevalidation.results.MoveValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.results.WinValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameMove;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameState;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GridSpace;

import ca.ucalgary.seng300.platformcore.game.gameui.MoveResult;
import ca.ucalgary.seng300.platformcore.game.gameui.QuitResult;


import java.util.HashMap;

public class ConnectFourGame extends Game {
    private State state;
    private Player current;
    private final HashMap<UserID, Piece> playerPieceMapping = new HashMap<>();

    private final GameValidation validator = new GameValidation();
    private final GameHandler handler = new GameHandler();
    private GameState gameState;
    private final GameType gameType = GameType.CONNECTFOUR;

    public ConnectFourGame(GameType gameType, int rowSize, int colSize, Player p1, Player p2) {
        super(
                gameType,
                rowSize < 1 ? 6 : rowSize,
                colSize < 1 ? 7 : colSize,
                p1,
                p2
        );
        clear();
        state = State.ONGOING;
        current = p1;
        Piece[][] gameBoard = copyBoard();
        playerPieceMapping.put(p1.getID(), ConnectFourPiece.RED);
        playerPieceMapping.put(p2.getID(), ConnectFourPiece.YELLOW);
        gameState = new GameState(gameType, new UserID[]{p1.getID(), p2.getID()},
                                  playerPieceMapping, gameBoard); // again should be player IDs
    }

    private Piece[][] copyBoard(){
        int m = getRowSize(), n = getColSize();
        Piece[][] copy = new Piece[m][n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                copy[i][j] = board.getCellPiece(i,j);
            }
        }
        return copy;
    }

    private void clear() {
        for (int i = 0; i < getRowSize(); i++) {
            for (int j = 0; j < getColSize(); j++) {
                board.updateCell(i,j, ConnectFourPiece.EMPTY);
            }
        }
    }

    public QuitResult quit() {
        clear();
        return new QuitResult(true, "", true,
                              playerPieceMapping.get(current).toString());
    }

    //Assuming if there is a win, it was the player who just made the move
    private void updateState() {
        Piece[][] gameBoard = copyBoard();
        gameState = new GameState(gameType, new int[]{Integer.parseInt(players[0].getID()),
                                                      Integer.parseInt(players[1].getID())},
                playerPieceMapping, gameBoard); // again should be player IDs
        WinValidationResult wvr = validator.validateWin(gameState, playerPieceMapping);
        if (wvr.hasWinner() && current == players[0]) {
            state = State.RED_WON;
        }
        else if (wvr.hasWinner() && current == players[1]) {
            state = State.YELLOW_WON;
        }

        else if (draw) {
            state = State.DRAW;
        }
    }

    private MoveResult handleMove(int col) {
        GridSpace destination = new GridSpace(0, col);
        GridSpace origin = new GridSpace(0, 0); // garbage values
        GameMove move = new GameMove(
                current.getID(), destination, origin, playerPieceMapping.get(current.getID())
        );
        MoveValidationResult mvr = validator.validateMove(gameType, gameState,
                                                          current.getID(), move);
        if (mvr.isValid()) {
            // Drop piece to the lowest empty row in that column
            int row = getRowSize() - 1;
            while (row > 0 && !board.getCellPiece(row, col).isEmpty()) {
                row--;
            }
            board.updateCell(row, col, playerPieceMapping.get(current.getID()));
            updateState();
            boolean win;
            boolean draw;
            switch (state) {
                case ONGOING:
                    win = draw = false;
                    break;
                case DRAW:
                    win = false;
                    draw = true;
                    break;
                case RED_WON, YELLOW_WON:
                    win = true;
                    draw = false;
                    break;
            }

            return new MoveResult(true, mvr.getMessage(), row, col,
                                  playerPieceMapping.get(current.getID()).toString(),
                                  playerPieceMapping.get(getNextPlayer().getID()).toString(),
                                  win, draw);
        }
        else {
            return new MoveResult(false, mvr.getMessage(), -1, col,
                                   playerPieceMapping.get(current.getID()).toString(),
                                   playerPieceMapping.get(getNextPlayer().getID()).toString(),
                                   false, false);
        }
    }
    public Player getCurrentPlayer() {
        return current;
    }

    private Player getNextPlayer() {
        if (current == players[0]) return players[1];
        else return players[0];
    }

    private void switchPlayer() {
        if (current == players[0]) current = players[1];
        else current = players[0];
    }
}
