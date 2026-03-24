package ca.ucalgary.seng300.validation.gamevalidation;

import ca.ucalgary.seng300.validation.gamevalidation.enums.*;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.*;
import ca.ucalgary.seng300.validation.gamevalidation.results.*;

import java.util.HashMap;

// TODO setup J UNIT, create test cases (for rough draft and final draft), fix any errors within code, make code higher quality/more efficient
// TODO more validating code if necessary and create test cases for them
// TODO organize file structure and clean up / organize the GameValidation class (separating by helper functions, the main functions, etc...)

/**
 * GameValidation: Central logic unit for move and win validaion
 */

public class GameValidation {

    //---MAIN---VALIDATORS---

    // description TODO
    public MoveValidationResult validateMove(GameType gameType, GameState gameState, int currentPlayerID, GameMove move) {
        // UNIVERSAL CHECKS

        // 1.) Turn Authorization CHECK / TODO

        // 2.) Universal Bounds Check
        if (!isWithinBounds(gameState, move))   // error code if user tries to place move out of bounds
            return new MoveValidationResult(false, ValidationErrorCode.OUT_OF_BOUNDS, "This move is out of bounds");
        // 3.) Universal Cell Occupancy Check
        if (isCellOccupied(gameState, move)) {   // error code if user tries to place move in an occupied cell
            return new MoveValidationResult(false, ValidationErrorCode.CELL_OCCUPIED, "This cell is already taken");
        }

        // GAME SPECIFIC ROUTING

        // 4.) TIC TAC TOE CHECK (no extra checks required)
        if (gameType == GameType.TIC_TAC_TOE) { //
            return new MoveValidationResult(true, null, "Move Accepted");
        // 5.) CONNECT 4 CHECK
        } else if (gameType == GameType.CONNECT_4) {
            return validateConnect4Gravity(gameState, move);
        }
        return new MoveValidationResult(false, ValidationErrorCode.ILLEGAL_MOVE, "Unsupported Game"); // in case there is a bypass

    }

    // description TODO
    public WinValidationResult validateWin(GameState gameState, HashMap<Integer, GamePiece> playerIDToPiece) {
        WinValidationResult result;
        //determine which game rule to apply based on gamestate
        if (gameState.getGameType() == GameType.TIC_TAC_TOE) {
            result = checkTicTacToeWin(gameState, playerIDToPiece);
        } else if (gameState.getGameType() == GameType.CONNECT_4) {
            result = checkConnect4Win(gameState, playerIDToPiece);
        } else {
            // no known gametype
            return new WinValidationResult(false, -1);
        }
        //check if there's no winner and if board is full
        if (!result.hasWinner() && isBoardFull(gameState.getGameBoard())) {
            return new WinValidationResult(false, -1);
        }

        return result;
    }


    //--- GENERAL---HELPERS ---

    // description TODO
    private boolean isWithinBounds(GameState gameState, GameMove move) {
        GamePiece[][] board = gameState.getGameBoard();
        int r = move.getDestination().getRow(); // r is destination's row
        int c = move.getDestination().getColumn();  // c is destination's col
        return (r >= 0 && r < board.length && c >= 0 && c < board[0].length); // check if it is within the parameters of the gameBoard
    }

    // description TODO
    private boolean isCellOccupied(GameState gameState, GameMove move) {
        GamePiece[][] board = gameState.getGameBoard();
        // return true if clicked cell isn't empty
        return board[move.getDestination().getRow()][move.getDestination().getColumn()] != GamePiece.EMPTY;
    }

    // TODO works but we need to change it. needs fixing and may require changes where they are called as well

    // description TODO
    private int getPlayerFromPiece(GamePiece gamePiece, HashMap<Integer, GamePiece> playerIDToPiece) {
        // find player id associated with the piece (from hashmap)
        // hashmap lookup of keys
        for (Integer id : playerIDToPiece.keySet()){
            // for the current id check which piece they own
            GamePiece assignedPiece = playerIDToPiece.get(id);
            // if winning piece is the player's game piece return
            if (assignedPiece == gamePiece) {
                return id;
            }
        }
        return -1; // safety
    }

    // description TODO
    private boolean isBoardFull(GamePiece[][] board) {
        // going through each row and checking each cell's piece (if it's an empty gamepiece then board isn't full)
        for (GamePiece[] row : board) {
            for (GamePiece p : row) {
                if (p == GamePiece.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    // ---TIC-TAC-TOE---HELPERS---

    // description TODO
    private WinValidationResult checkTicTacToeWin(GameState gameState, HashMap<Integer, GamePiece> playerIDToPiece) {
        GamePiece[][] board = gameState.getGameBoard();
        // check row n columns
        for (int i = 0; i < 3; i++) {    //iterate through rows and columns by checking if there are any wins from either X or 0
            if (board[i][0] != GamePiece.EMPTY && board[i][0] == board[i][1] && board[i][1] == board[i][2]) {
                // return true and player ID from the winning piece
                return new WinValidationResult(true, getPlayerFromPiece(board[i][0], playerIDToPiece));
            }
            if (board[0][i] != GamePiece.EMPTY && board[0][i] == board[1][i] && board[1][i] == board[2][i]) {
                return new WinValidationResult(true, getPlayerFromPiece(board[0][i], playerIDToPiece));
            }
        }
        // check the two diagonals
        if (board[0][0] != GamePiece.EMPTY && board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
            return new WinValidationResult(true, getPlayerFromPiece(board[0][0], playerIDToPiece));
        }
        if (board[0][2] != GamePiece.EMPTY && board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
            return new WinValidationResult(true, getPlayerFromPiece(board[0][2], playerIDToPiece));
        }
        return new WinValidationResult(false, -1);
    }

    // ---CONNECT-4---HELPERS---

    // description TODO
    private MoveValidationResult validateConnect4Gravity(GameState gameState, GameMove move) {
        int r = move.getDestination().getRow();
        int c = move.getDestination().getColumn();
        GamePiece[][] board = gameState.getGameBoard();
        //check if it is the bottom row or if there is a piece directly below
        if (r < board.length - 1 && board[r + 1][c] == GamePiece.EMPTY) {
            return new MoveValidationResult(false, ValidationErrorCode.ILLEGAL_MOVE, "Connect 4 piece MUST fall to the bottom or rest on another piece");
        }
        return new MoveValidationResult(true, null, "Move Accepted");
    }

    // description TODO
    private WinValidationResult checkConnect4Win(GameState gameState, HashMap<Integer, GamePiece> playerIDToPiece) {
        GamePiece[][] board = gameState.getGameBoard();
        int rows = board.length;
        int cols = board[0].length;
        // check winning conditions through all rows and columns of board
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                GamePiece p = board[r][c];
                if (p == GamePiece.EMPTY) continue;
                // Horizontal Check
                if (c + 3 < cols && p == board[r][c + 1] && p == board[r][c + 2] && p == board[r][c + 3]) {
                    return new WinValidationResult(true, getPlayerFromPiece(p, playerIDToPiece));
                }
                // Vertical Check
                if (r + 3 < rows && p == board[r + 1][c] && p == board[r + 2][c] && p == board[r + 3][c]) {
                    return new WinValidationResult(true, getPlayerFromPiece(p, playerIDToPiece));
                }
                // Diagonal Down Left
                if (r + 3 < rows && c - 3 >= 0 && p == board[r + 1][c - 1] && p == board[r + 2][c - 2] && p == board[r + 3][c - 3]) {
                    return new WinValidationResult(true, getPlayerFromPiece(p, playerIDToPiece));
                }
                // Diagonal Down Right
                if (r + 3 < rows && c + 3 < cols && p == board[r + 1][c + 1] && p == board[r + 2][c + 2] && p == board[r + 3][c + 3]) {
                    return new WinValidationResult(true, getPlayerFromPiece(p, playerIDToPiece));
                }
            }
        }
        return new WinValidationResult(false, -1);
    }
}
