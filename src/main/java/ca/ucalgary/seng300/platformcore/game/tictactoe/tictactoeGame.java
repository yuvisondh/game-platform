package ca.ucalgary.seng300.platformcore.game.tictactoe;

import ca.ucalgary.seng300.network.handler.client.GameHandler;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Game;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.validation.gamevalidation.enums.GamePiece;

import ca.ucalgary.seng300.validation.gamevalidation.GameValidation;
import ca.ucalgary.seng300.validation.gamevalidation.results.MoveValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.results.WinValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameMove;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameState;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GridSpace;

import java.util.HashMap;


public class tictactoeGame extends Game {
    private State state;
    private Player currentPlayer;
    private final HashMap<Integer, GamePiece> playerPieceMapping = new HashMap<>();

    private final GameValidation validator = new GameValidation();
    private final GameHandler gameHandler = new GameHandler();
    private GameState gameState;
    private final GameType gameType = GameType.TICTACTOE;
    private String lastMoveError;


    public tictactoeGame(int rowSize, int colSize, Player p1, Player p2) {
        super(
                rowSize < 1 ? 3 : rowSize,
                colSize < 1 ? 3 : colSize,
                p1,
                p2
        );
        clear();
        state = State.ONGOING;
        currentPlayer = p1;
        GamePiece[][] gameBoard = copyBoard();
        playerPieceMapping.put(Integer.parseInt(p1.getID()), GamePiece.X);
        playerPieceMapping.put(Integer.parseInt(p2.getID()), GamePiece.O);
        gameState = new GameState(gameType, new int[]{Integer.parseInt(p1.getID()), Integer.parseInt(p2.getID())}, playerPieceMapping, gameBoard);
    }



    public void receiveData(tictactoeMove move){
        if (move.getRow() == -1){
            quit();
        } else {
            if(handleMove(move.getRow(), move.getCol())){
                if(hasWin() == null){
                    //valid move with no winner
                    sendData(new tictactoeMove(move.getRow(), move.getCol(),
                            currentPlayer.getID()));
                }
            } else {
                //invalid move
                sendData(new tictactoeMove(move.getRow(), move.getCol(),
                        currentPlayer.getID(), lastMoveError));
            }
        }

    }



    private boolean handleMove(int row, int col) {
        GridSpace destination = new GridSpace(row, col);
        GridSpace origin = new GridSpace(0,0);
        GameMove move = new GameMove(Integer.parseInt(currentPlayer.getID()), destination, origin, playerPieceMapping.get(Integer.parseInt(currentPlayer.getID())));

        MoveValidationResult mvr = validator.validateMove(gameType, gameState, Integer.parseInt(currentPlayer.getID()), move);
        if (mvr.isValid()) {
            board.updateCell(row, col, playerPieceMapping.get(Integer.parseInt(currentPlayer.getID())));
            updateState();
            return true;
        } else {
            lastMoveError = mvr.getMessage();
            return false;
        }
    }

    private void updateState() {
        GamePiece[][] gameBoard = copyBoard();
        gameState = new GameState(gameType,
                new int[]{Integer.parseInt(players[0].getID()),
                        Integer.parseInt(players[1].getID())},
                playerPieceMapping, gameBoard);

        WinValidationResult wvr = validator.validateWin(gameState, playerPieceMapping);
        if (wvr.hasWinner() && currentPlayer == players[0]) {
            state = State.X_WON;
            finish();
        } else if (wvr.hasWinner() && currentPlayer == players[1]) {
            state = State.O_WON;
            finish();
        } else {
            switchPlayer();
        }
    }

    private GamePiece[][] copyBoard() {
        int m = getRowSize();
        int n = getColSize();
        GamePiece[][] copy = new GamePiece[m][n]; //renamed from board to copy
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                copy[i][j] = (GamePiece) board.getCellPiece(i,j);
            }
        }
        return copy;
    }


    private void clear() {
        for (int i = 0; i < getRowSize(); i++) {
            for (int j = 0; j < getColSize(); j++) {
                board.updateCell(i,j, GamePiece.EMPTY);
            }
        }
    }


    public void quit() {
        switchPlayer();
        String winnerID = currentPlayer.getID();
        switchPlayer();
        String loserID = currentPlayer.getID();

        sendData(new tictactoeMove(-1,-1,currentPlayer.getID(), winnerID, loserID));
            clear();
    }

    public void finish() {
        Player winner = currentPlayer;

        switchPlayer();
        Player loser = currentPlayer;
        sendData(new tictactoeMove(-1, -1, winner.getID(), winner.getID(), loser.getID()));
    }

    public Player hasWin(){
        if (state == State.X_WON){
            return players[0];
        }else if (state == State.O_WON){
            return players[1];
        }
        return null;
    }

    public void sendData(tictactoeMove result){
        //gameHandler.receive(result);

    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    private void switchPlayer() {
        if (currentPlayer == players[0]) {
            currentPlayer = players[1];
        }
        else {
            currentPlayer = players[0];
        }
    }
}
