package ca.ucalgary.seng300.platformcore.game.tictactoe;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Game;
import ca.ucalgary.seng300.platformcore.game.GameState;
import ca.ucalgary.seng300.platformcore.game.GridSpace;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.gamevalidation.GameValidation;
import ca.ucalgary.seng300.validation.gamevalidation.results.MoveValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.results.WinValidationResult;
import ca.ucalgary.seng300.platformcore.game.GameMove;

import java.util.HashMap;


public class TicTacToeGame extends Game {
    private TicTacToeState state;
    private Player currentPlayer;
    private final HashMap<UserID, TicTacToePiece> playerPieceMapping = new HashMap<>();

    private final GameValidation validator = new GameValidation();
    private GameState gameState;
    private final GameType gameType = GameType.TICTACTOE;
    private String lastMoveError;


    public TicTacToeGame(int rowSize, int colSize, Player p1, Player p2) {
        super(
            GameType.TICTACTOE,
            rowSize < 1 ? 3 : rowSize,
            colSize < 1 ? 3 : colSize,
            p1,
            p2
        );
        clear();
        state = TicTacToeState.ONGOING;
        currentPlayer = p1;
        TicTacToePiece[][] gameBoard = copyBoard();
        playerPieceMapping.put(p1.getID(), TicTacToePiece.X);
        playerPieceMapping.put(p2.getID(), TicTacToePiece.O);
        gameState = new GameState(gameType, new UserID[]{p1.getID(), p2.getID()}, playerPieceMapping, gameBoard);
    }



    public TicTacToeResult makeMove(TicTacToeMove move){
        if (move.getRow() == -1){
            return quit();
        } else {
            if(handleMove(move.getRow(), move.getCol())){
                if(hasWin() == null){
                    //valid move with no winner
                    return new TicTacToeResult(move.getRow(), move.getCol(),
                            currentPlayer.getID());
                } else {
                    //valid move & a winner
                    return finish();
                }
            } else {
                //invalid move
                return new TicTacToeResult(move.getRow(), move.getCol(),
                        currentPlayer.getID(), lastMoveError);
            }
            }

    }



    private boolean handleMove(int row, int col) {
        GridSpace destination = new GridSpace(row, col);
        GridSpace origin = new GridSpace(0,0);
        GameMove move = new GameMove(currentPlayer.getID(), destination, origin, playerPieceMapping.get(currentPlayer.getID()));

        MoveValidationResult mvr = validator.validateMove(gameType, gameState, currentPlayer.getID(), move);
        if (mvr.isValid()) {
            board.updateCell(row, col, playerPieceMapping.get(currentPlayer.getID()));
            updateState();
            return true;
        } else {
            lastMoveError = mvr.getMessage();
            return false;
        }
    }

    private void updateState() {
        TicTacToePiece[][] gameBoard = copyBoard();
        gameState = new GameState(gameType,
                new UserID[]{players[0].getID(),
                        players[1].getID()},
                playerPieceMapping, gameBoard);

        WinValidationResult wvr = validator.validateWin(gameState, playerPieceMapping);
        if (wvr.hasWinner() && currentPlayer == players[0]) {
            state = TicTacToeState.X_WON;
            finish();
        } else if (wvr.hasWinner() && currentPlayer == players[1]) {
            state = TicTacToeState.O_WON;
            finish();
        } else {
            switchPlayer();
        }
    }

    private TicTacToePiece[][] copyBoard() {
        int m = getRowSize();
        int n = getColSize();
        TicTacToePiece[][] copy = new TicTacToePiece[m][n]; //renamed from board to copy
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                copy[i][j] = (TicTacToePiece) board.getCellPiece(i,j);
            }
        }
        return copy;
    }


    private void clear() {
        for (int i = 0; i < getRowSize(); i++) {
            for (int j = 0; j < getColSize(); j++) {
                board.updateCell(i,j, TicTacToePiece.EMPTY);
            }
        }
    }


    public TicTacToeResult quit() {
        switchPlayer();
        UserID winnerID = currentPlayer.getID();
        switchPlayer();
        UserID loserID = currentPlayer.getID();

        clear();
        return new TicTacToeResult(-1,-1,currentPlayer.getID(), winnerID, loserID);

    }

    public TicTacToeResult finish() {
        Player winner = currentPlayer;

        switchPlayer();
        Player loser = currentPlayer;
        return new TicTacToeResult(-1, -1, winner.getID(), winner.getID(), loser.getID());
    }

    public Player hasWin(){
        if (state == TicTacToeState.X_WON){
            return players[0];
        }else if (state == TicTacToeState.O_WON){
            return players[1];
        }
        return null;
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
