package ca.ucalgary.seng300.validation.gamevalidation;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Piece;
import ca.ucalgary.seng300.validation.gamevalidation.results.MoveValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.results.WinValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.enums.ValidationErrorCode;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameMove;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameState;

import java.util.HashMap;

/**
 * GameValidation: Central logic unit for move and win validation
 */

public class GameValidation {

    //---MAIN---VALIDATORS---

    // Coordinates Validation Pipeline to check if a specific game move is legal
    public static MoveValidationResult validateMove(GameType gameType, GameState gameState, String currentPlayerID, GameMove move) {
        //NULL SAFETY
        if (gameState == null || move == null || gameState.getGameBoard() == null || gameState.getPlayerIDToPiece() == null || gameState.getPlayerIDToPiece().get(currentPlayerID) == null) {
            return new MoveValidationResult(false, ValidationErrorCode.ILLEGAL_MOVE, "Missing game data");
        }

        // UNIVERSAL CHECKS

        // 0.) Turn Authorization CHECK
        if (!java.util.Objects.equals(move.getPlayerID(), currentPlayerID)) {
            return new MoveValidationResult(false, ValidationErrorCode.INVALID_TURN, "It is not your turn");
        }
        // 1.) Correct Player to Piece
        Piece assignedPiece = gameState.getPlayerIDToPiece().get(currentPlayerID);
        if (move.getDestinationPiece() != assignedPiece){
            return new MoveValidationResult(false, ValidationErrorCode.ILLEGAL_MOVE, "You cannot place your opponent's piece");
        }

        // 2.) Universal Bounds Check
        if (!isWithinBounds(gameState, move))   // error code if user tries to place move out of bounds
            return new MoveValidationResult(false, ValidationErrorCode.OUT_OF_BOUNDS, "This move is out of bounds");

        // 3.) Universal Cell Occupancy Check
        if (isCellOccupied(gameState, move)) {   // error code if user tries to place move in an occupied cell
            return new MoveValidationResult(false, ValidationErrorCode.CELL_OCCUPIED, "This cell is already taken");
        }

        // GAME SPECIFIC ROUTING

        // 4.) TIC-TAC-TOE CHECK (no extra checks required)
        if (gameType == GameType.TICTACTOE) { //
            return new MoveValidationResult(true, null, "Move Accepted");

        // 5.) CONNECT 4 CHECK
        } else if (gameType == GameType.CONNECTFOUR) {
            return validateConnect4Gravity(gameState, move);
        }
        return new MoveValidationResult(false, ValidationErrorCode.ILLEGAL_MOVE, "Unsupported Game"); // in case there is a bypass

    }

    // Coordinates Validation Pipeline to identify a winner or confirmation of a draw during terminal state checks
    public static WinValidationResult validateWin(GameState gameState, HashMap<String, Piece> playerIDToPiece) {
        // NULL SAFETY
        if (gameState == null || playerIDToPiece == null) {
            return new WinValidationResult(false, false, "");
        }

        WinValidationResult result;
        GameType type = gameState.getGameType();
        // GAME SPECIFIC ROUTING

        // 1.) TIC-TAC-TOE CHECK
        if (type == GameType.TICTACTOE) {
            result = checkTicTacToeWin(gameState, playerIDToPiece);
        // 2.) CONNECT 4 CHECK
        } else if (type == GameType.CONNECTFOUR) {
            result = checkConnect4Win(gameState, playerIDToPiece);
        } else {
            // no known gametype
            return new WinValidationResult(false, false, "");
        }
        // UNIVERSAL CHECKS

        // 3.) DRAW CHECK
        if (!result.hasWinner() && isBoardFull(gameState.getGameBoard())) {
            return new WinValidationResult(false, true, "");
        }

        return result;
    }


    //--- GENERAL---HELPERS ---

    // Checks if target row and column indices of a move exists within the current game board array
    private static boolean isWithinBounds(GameState gameState, GameMove move) {
        Piece[][] board = gameState.getGameBoard();
        int r = move.getDestination().row; // r is destination's row
        int c = move.getDestination().column;  // c is destination's col
        return (r >= 0 && r < board.length && c >= 0 && c < board[0].length); // check if it is within the parameters of the gameBoard
    }

    // Checks if the specific coordinates on the gameboard to make sure the target space is empty
    private static boolean isCellOccupied(GameState gameState, GameMove move) {
        Piece[][] board = gameState.getGameBoard();
        // return true if clicked cell isn't empty
        return !board[move.getDestination().row][move.getDestination().column].isEmpty();
    }



    // Performs reverse lookup in the hashmap to link winning game piece symbol to the player who placed it
    private static String getPlayerFromPiece(Piece gamePiece, HashMap<String, Piece> playerIDToPiece) {
        // EMPTY PIECE SAFETY
        if (gamePiece == null || gamePiece.isEmpty()) {
            return "";
        }
        // find player id associated with the piece (from hashmap)
        // hashmap lookup of keys
        for (String id : playerIDToPiece.keySet()){
            // for the current id check which piece they own
            Piece assignedPiece = playerIDToPiece.get(id);
            // if winning piece is the player's game piece return
            if (assignedPiece == gamePiece) {
                return id;
            }
        }
        return "";
    }

    // Checks every cell on the board to see if any legal moves remain, if not then the game has reached a draw
    private static boolean isBoardFull(Piece[][] board) {
        // going through each row and checking each cell's piece (if it's an empty gamepiece then board isn't full)
        for (Piece[] row : board) {
            for (Piece p : row) {
                if (p == null || p.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    // ---TIC-TAC-TOE---HELPERS---

    // Checks 3x3 grid for any horizontal, vertical, or diagonal sequence of 3 in a row matching (not empty) pieces
    private static WinValidationResult checkTicTacToeWin(GameState gameState, HashMap<String, Piece> playerIDToPiece) {
        Piece[][] board = gameState.getGameBoard();
        // check row n columns
        for (int i = 0; i < 3; i++) {    //iterate through rows and columns by checking if there are any wins from either X or 0
            if (!board[i][0].isEmpty() && board[i][0] == board[i][1] && board[i][1] == board[i][2]) {
                // return true and player ID from the winning piece
                return new WinValidationResult(true, false, getPlayerFromPiece(board[i][0], playerIDToPiece));
            }
            if (!board[0][i].isEmpty() && board[0][i] == board[1][i] && board[1][i] == board[2][i]) {
                return new WinValidationResult(true, false, getPlayerFromPiece(board[0][i], playerIDToPiece));
            }
        }
        // check the two diagonals
        if (!board[1][1].isEmpty()) {
            if ((board[0][0] == board[1][1] && board[1][1] == board[2][2]) || (board[0][2] == board[1][1] && board[1][1] == board[2][0])){
                return new WinValidationResult(true, false, getPlayerFromPiece(board[1][1], playerIDToPiece));
            }
        }

        return new WinValidationResult(false, false, "");
    }

    // ---CONNECT-4---HELPERS---

    // Verifies Connect 4 piece is being placed in the lowest possible row of a column (whether at the bottom or right on top of another piece)
    private static MoveValidationResult validateConnect4Gravity(GameState gameState, GameMove move) {
        int r = move.getDestination().row;
        int c = move.getDestination().column;
        Piece[][] board = gameState.getGameBoard();
        //check if it is the bottom row or if there is a piece directly below
        if (r < board.length - 1 && board[r + 1][c].isEmpty()) {
            return new MoveValidationResult(false, ValidationErrorCode.ILLEGAL_MOVE, "Connect 4 piece MUST fall to the bottom or rest on another piece");
        }
        return new MoveValidationResult(true, null, "Move Accepted");
    }

    // Checks 6x7 grid for any horizontal, vertical, or diagonal sequence of 4 in a row matching (not empty) pieces
    private static WinValidationResult checkConnect4Win(GameState gameState, HashMap<String, Piece> playerIDToPiece) {
        Piece[][] board = gameState.getGameBoard();
        int rows = board.length;
        int cols = board[0].length;
        // check winning conditions through all rows and columns of board
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Piece p = board[r][c];
                if (p == null || p.isEmpty()) continue;
                // Horizontal Check
                if (c + 3 < cols && p == board[r][c + 1] && p == board[r][c + 2] && p == board[r][c + 3]) {
                    return new WinValidationResult(true, false, getPlayerFromPiece(p, playerIDToPiece));
                }
                // Vertical Check
                if (r + 3 < rows && p == board[r + 1][c] && p == board[r + 2][c] && p == board[r + 3][c]) {
                    return new WinValidationResult(true, false, getPlayerFromPiece(p, playerIDToPiece));
                }
                // Diagonal Down Left
                if (r + 3 < rows && c - 3 >= 0 && p == board[r + 1][c - 1] && p == board[r + 2][c - 2] && p == board[r + 3][c - 3]) {
                    return new WinValidationResult(true, false, getPlayerFromPiece(p, playerIDToPiece));
                }
                // Diagonal Down Right
                if (r + 3 < rows && c + 3 < cols && p == board[r + 1][c + 1] && p == board[r + 2][c + 2] && p == board[r + 3][c + 3]) {
                    return new WinValidationResult(true, false, getPlayerFromPiece(p, playerIDToPiece));
                }
            }
        }

        return new WinValidationResult(false, false, "");
    }
}
