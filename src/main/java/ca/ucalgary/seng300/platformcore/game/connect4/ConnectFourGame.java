package ca.ucalgary.seng300.platformcore.game.connect4;

import ca.ucalgary.seng300.network.handler.server.GameHandler;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Game;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.game.Piece;

import ca.ucalgary.seng300.validation.gamevalidation.GameValidation;
import ca.ucalgary.seng300.validation.gamevalidation.results.MoveValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.results.WinValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameMove;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameState;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GridSpace;


import java.util.HashMap;
import java.util.Objects;

public class ConnectFourGame extends Game {
    private State state;
    private Player current;
    private final HashMap<Integer, Piece> playerPieceMapping = new HashMap<>();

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
        playerPieceMapping.put(Integer.parseInt(p1.getID()), ConnectFourPiece.RED);
        playerPieceMapping.put(Integer.parseInt(p2.getID()), ConnectFourPiece.YELLOW);
        gameState = new GameState(gameType, new int[]{Integer.parseInt(p1.getID()), Integer.parseInt(p2.getID())},
                                  playerPieceMapping, gameBoard); // again should be player IDs
    }

    /*public void start() {
        while (state == State.ONGOING) {
            current = getCurrentPlayer();

            int moveCol = getMove();
            if (moveCol == -1) {
                // interrupted, game was quit mid-wait
                break;
            }

            GridSpace destination = new GridSpace(0, moveCol);
            GridSpace origin = new GridSpace(0, 0);
            GameMove move = new GameMove(
                    current, destination, origin,
                    playerPieceMapping.get(current.getID())
            );

            MoveValidationResult mvr = validator.validateMove(gameType, gameState, current.getID(), move);
            if (!mvr.isValid()) {
                handleMoveError(mvr);
                continue; // ask for another move, don't switch player
            }

            // Drop piece to lowest empty row in that column
            int row = getRowSize() - 1;
            while (row > 0 && board.getCellPiece(row, moveCol) != connect4Piece.EMPTY) {
                row--;
            }
            board.updateCell(row, moveCol, playerPieceMapping.get(current.getID()));

            WinValidationResult wvr = validator.validateWin(gameState, playerPieceMapping);
            if (wvr.hasWinner()) {
                finish();
                break;
            }

            switchPlayer();
        }
    }*/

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

    public void quit() {
        switchPlayer();
        WinValidationResult wvr = new WinValidationResult(true, Integer.parseInt(current.getID()));
        // send this data to handler
        clear();
    }

    public void finish() {
        Player winner = current;
        String winID = winner.getID();
        // send (winnerID, loserID)
        switchPlayer();
        Player loser = current;
        String losID = loser.getID();
        //exit the game object
    }

    // -1 signals quitting
    // positive integers or zero mean index
    public void receiveData(String data) {
        if (Objects.equals(data, "-1")) {
            quit();
        }
        else {
            if (handleMove(data.charAt(0))) {
                // send response that move is accepted
            }
            else {
                // send error response, ideally the entire moveValidation result or at least the message
            }
        }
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
            finish();
        }
        else if (wvr.hasWinner() && current == players[1]) {
            state = State.YELLOW_WON;
            finish();
        }
        /*
        else if (draw) {
            state = State.DRAW;
            finish();
        }
         */
    }

    private boolean handleMove(int col) {
        GridSpace destination = new GridSpace(0, col);
        GridSpace origin = new GridSpace(0, 0); // garbage values
        GameMove move = new GameMove(
                Integer.parseInt(current.getID()), destination, origin,
                playerPieceMapping.get(Integer.parseInt(current.getID()))
        ); // need to integrate
        MoveValidationResult mvr = validator.validateMove(gameType, gameState,
                                                          Integer.parseInt(current.getID()),
                                                          move);
        if (mvr.isValid()) {
            // Drop piece to the lowest empty row in that column
            int row = getRowSize() - 1;
            while (row > 0 && !board.getCellPiece(row, col).isEmpty()) {
                row--;
            }
            board.updateCell(row, col, playerPieceMapping.get(Integer.parseInt(current.getID())));
            updateState();
            // send data to handler
            return true;
        }
        else {
            // send error - e.g mvr itself;
            return false;
        }
    }

    public String sendData(String data) {
        // send string to handler
    }

    public Player getCurrentPlayer() {
        return current;
    }

    private void switchPlayer() {
        if (current == players[0]) current = players[1];
        else current = players[0];
    }
}
