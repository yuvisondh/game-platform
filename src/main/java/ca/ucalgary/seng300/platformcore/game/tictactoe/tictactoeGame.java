package ca.ucalgary.seng300.platformcore.game.tictactoe;

import ca.ucalgary.seng300.network.handler.client.GameHandler;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Game;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.game.Piece;
import ca.ucalgary.seng300.platformcore.game.validationstubs.*;

import java.util.HashMap;
import java.util.Objects;


public class tictactoeGame extends Game {
    private State state;
    private Player currentPlayer;
    private final HashMap<Integer, tictactoePiece> playerPieceMapping = new HashMap<>();

    private final GameValidation validator = new GameValidation();
    private final GameHandler gameHandler = new GameHandler();
    private GameState gameState;
    private final GameType gameType = GameType.TICTACTOE;
    private String lastMoverError;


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
        Piece[][] gameBoard = copyBoard();
        playerPieceMapping.put(Integer.parseInt(p1.getID()), tictactoePiece.X);
        playerPieceMapping.put(Integer.parseInt(p2.getID()), tictactoePiece.O);
        gameState = new GameState(gameType, new int[]{Integer.parseInt(p1.getID()), Integer.parseInt(p2.getID())}, playerPieceMapping, board);
    }


   /* public void start() {
        while (state == State.ONGOING) {
            currentPlayer = getCurrentPlayer();

            int[] moveCoords = getMove();
            if (moveCoords[0] == -1){
                quit();
                break;
            }

            GridSpace destination = new GridSpace(moveCoords[0], moveCoords[1]);
            GridSpace origin = new GridSpace(0,0);
            GameMove move = new GameMove(Integer.parseInt(currentPlayer.getID()), destination, origin, playerPieceMapping.get(Integer.parseInt(currentPlayer.getID())));

            MoveValidationResult mvr = validator.validateMove(gameType, gameState, Integer.parseInt(currentPlayer.getID()), move);

            if (!mvr.isValid()){
                handleMoveError(mvr);
                continue; //ask for another move and don't switch player
            }

            //applying move to board.
            board.updateCell(moveCoords[0], moveCoords[1],
                    playerPieceMapping.get(Integer.parseInt(currentPlayer.getID())));

            notifyUI(moveCoords[0], moveCoords[1]);

            //updating game state after move is applied.
            gameState = new GameState(gameType, new int[]{Integer.parseInt(players[0].getID()), Integer.parseInt(players[1].getID())}, playerPieceMapping, board);

            //check for win after move is applied.
            WinValidationResult wvr = validator.validateWin(gameState, playerPieceMapping);
            if (wvr.hasWinner()) {
                finish(wvr);
                break;
            } else if (wvr.getWinnerID() == -1 && !wvr.hasWinner()) {
                state = State.DRAW;
                break;
            }

            switchPlayer();
        }
        }*/


    public void receiveData(){

    }

    private boolean handleMove(int row, int col) {
        GridSpace destination = new GridSpace(moveCoords[0], moveCoords[1]);
        GridSpace origin = new GridSpace(0,0);
        GameMove move = new GameMove(Integer.parseInt(currentPlayer.getID()), destination, origin, playerPieceMapping.get(Integer.parseInt(currentPlayer.getID())));

        MoveValidationResult mvr = validator.validateMove(gameType, gameState, Integer.parseInt(currentPlayer.getID()), move);
        if (mvr.isValid()) {
            board.updateCell(row, col, playerPieceMapping.get(Integer.parseInt(currentPlayer.getID())));
            updateState();
            return true;
        } else {
            lastMoverError = mvr.getMessage();
            return false;
        }
    }

    private void updateState() {
        Piece[][] gameBoard = copyBoard();
        gameState = new GameState(gameType,
                new int[]{Integer.parseInt(players[0].getID()),
                        Integer.parseInt(players[1].getID())},
                playerPieceMapping, gameBoard);

        WinValidationResult wvr = validator.validateWin(gameState, playerPieceMapping);
        if (wvr.hasWinner() && current == players[0]) {
            state = State.X_WON;
            finish();
        } else if (wvr.hasWinner() && current == players[1]) {
            state = State.O_WON;
            finish();
        } else {
            switchPlayer();
        }
    }

    private Piece[][] copyBoard() {
        int m = getRowSize();
        int n = getColSize();
        Piece[][] board = new Piece[m][n];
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
                board.updateCell(i,j,tictactoePiece.EMPTY);
            }
        }
    }


    public void quit() {
        switchPlayer();
            WinValidationResult wvr = new WinValidationResult(true, Integer.parseInt(currentPlayer.getID()));
            //TODO: Send this to handler
            clear();
    }

    public void finish() {
        Player winner = currentPlayer;
        String winID = winner.getID();

        switchPlayer();
        Player loser = currentPlayer;
        String loserID = loser.getID();
        //TODO: Send (winnerID, loserID)
    }

    public Player hasWin(){
        if (state == State.X_WON){
            return players[0];
        }else if (state == State.O_WON){
            return players[1];
        }
        return null;
    }

    public boolean isDraw(){
        return state == State.DRAW;
    }

    public void sendData(tictactoeMove result){
        gameHandler.receive(result);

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
