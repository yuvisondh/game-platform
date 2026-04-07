package ca.ucalgary.seng300.validation.gamevalidation;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Piece;
import ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToePiece;
import ca.ucalgary.seng300.platformcore.game.connect4.ConnectFourPiece;
import ca.ucalgary.seng300.validation.gamevalidation.enums.ValidationErrorCode;
import ca.ucalgary.seng300.validation.gamevalidation.results.MoveValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.results.WinValidationResult;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameMove;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameState;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GridSpace;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

public class GameValidationTestNew {
    // Setting up strings for players 1 and 2
    private static final String Player1 = "P1";
    private static final String Player2 = "P2";

    // Setting up empty tic-tac-toe board
    private Piece[][] emptyTicTacToe() {
        Piece[][] board = new Piece[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c] = TicTacToePiece.EMPTY;
            }
        }
        return board;
    }

    // Setting up empty connect 4 board
    private Piece[][] emptyConnectFour() {
        Piece[][] board = new Piece[6][7];
        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 7; c++) {
                board[r][c] = ConnectFourPiece.EMPTY;
            }
        }
        return board;
    }

    // Initialized Player -> Piece for tic-tac-toe tests
    private HashMap<String, Piece> ticTacToePlayers() {
        HashMap<String, Piece> ticTacToePlayers = new HashMap<>();
        ticTacToePlayers.put(Player1, TicTacToePiece.X);
        ticTacToePlayers.put(Player2, TicTacToePiece.O);
        return ticTacToePlayers;
    }

    // Initialized player -> Piece for connect 4 tests
    private HashMap<String, Piece> connectFourPlayers() {
        HashMap<String, Piece> connectFourPlayers = new HashMap<>();
        connectFourPlayers.put(Player1, ConnectFourPiece.RED);
        connectFourPlayers.put(Player2, ConnectFourPiece.YELLOW);
        return connectFourPlayers;
    }

    // Setting up gamestate for use in each test
    private GameState newGameState(GameType gameType, HashMap<String, Piece> players, Piece[][] board) {
        return new GameState(gameType, new String[]{Player1, Player2}, players, board);
    }

    /**
     * NULL GAMESTATE, MOVE, AND BOARD + OTHER CHECKS
     */
    // CHECK NULL GAME STATE FOR TIC TAC TOE
    @Test
    void checkNullState_gameState_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameMove testMove = new GameMove(Player1, new GridSpace(1, 1), new GridSpace(-1, -1), TicTacToePiece.X);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, null, Player1, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.ILLEGAL_MOVE, result.getErrorCode());
        assertEquals("Missing game data", result.getMessage());
    }

    // CHECK NULL PLAYER MOVE FOR TIC TAC TOE
    @Test
    void checkNullState_move_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), board);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player1, null);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.ILLEGAL_MOVE, result.getErrorCode());
        assertEquals("Missing game data", result.getMessage());
    }

    // CHECK NULL GAME BOARD FOR TIC TAC TOE
    @Test
    void checkNullState_board_ticTacToe() {
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), null);
        GameMove testMove = new GameMove(Player1, new GridSpace(1, 1), new GridSpace(-1, -1), TicTacToePiece.X);


        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player1, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.ILLEGAL_MOVE, result.getErrorCode());
        assertEquals("Missing game data", result.getMessage());
    }

    // CHECK NULL PLAYER ID FOR TIC TAC TOE
    @Test
    void checkNullState_playerIDToPiece_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, null, emptyTicTacToe());
        GameMove testMove = new GameMove(Player1, new GridSpace(1, 1), new GridSpace(-1, -1), TicTacToePiece.X);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player1, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.ILLEGAL_MOVE, result.getErrorCode());
        assertEquals("Missing game data", result.getMessage());
    }

    /**
     * MOVE VALIDATION TESTS FOR TIC-TAC-TOE GAMES
     * Tests that check for: valid moves, invalid moves: out of bounds, cell occupied, wrong player turn, wrong piece placed
     * 1 test for valid move, 2 for out-of-bounds, 1 for cell occupied, 2 for wrong player turn, 2 for wrong player piece
     */

    // Test for a(ny) valid tic-tac-toe move (in board bounds, open cell, correct player move, etc.), SHOULD RETURN TRUE.
    @Test
    void validateMove_validMove_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), board);
        GameMove testMove = new GameMove(Player1, new GridSpace(1, 1), new GridSpace(-1, -1), TicTacToePiece.X);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player1, testMove);

        assertTrue(result.isValid());
        assertNull(result.getErrorCode());
        assertEquals("Move Accepted", result.getMessage());
    }

    // Test to see if a move is out of bounds (larger index) in tic-tac-toe
    @Test
    void validateMove_invalidMove_outOfBounds_largeIndex_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), board);
        GameMove testMove = new GameMove(Player1, new GridSpace(4, 4), new GridSpace(-1, -1), TicTacToePiece.X);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player1, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.OUT_OF_BOUNDS, result.getErrorCode());
        assertEquals("This move is out of bounds", result.getMessage());
    }

    // Test to see if a move is out of bounds (negative index) in tic-tac-toe
    @Test
    void validateMove_invalidMove_outOfBounds_negativeIndex_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), board);
        GameMove testMove = new GameMove(Player1, new GridSpace(-2, -2), new GridSpace(-1, -1), TicTacToePiece.X);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player1, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.OUT_OF_BOUNDS, result.getErrorCode());
        assertEquals("This move is out of bounds", result.getMessage());
    }

    // Test to see if a cell is occupied by any piece in tic-tac-toe
    @Test
    void validateMove_invalidMove_cellOccupied_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), board);
        board[1][1] = TicTacToePiece.O;
        GameMove testMove = new GameMove(Player1, new GridSpace(1, 1), new GridSpace(-1, -1), TicTacToePiece.X);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player1, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.CELL_OCCUPIED, result.getErrorCode());
        assertEquals("This cell is already taken", result.getMessage());
    }

    // Two tests that check for invalid turns from players 1 and 2 in tic-tac-toe, P1 moves, but it's P2's turn
    @Test
    void validateMove_invalidMove_wrongPlayerTurn1_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), board);
        GameMove testMove = new GameMove(Player1, new GridSpace(1, 1), new GridSpace(-1, -1), TicTacToePiece.X);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player2, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.INVALID_TURN, result.getErrorCode());
        assertEquals("It is not your turn", result.getMessage());
    }

    // Two tests that check for invalid turns from players 1 and 2 in tic-tac-toe, P2 moves, but it's P1's turn
    @Test
    void validateMove_invalidMove_wrongPlayerTurn2_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), board);
        GameMove testMove = new GameMove(Player2, new GridSpace(1, 1), new GridSpace(-1, -1), TicTacToePiece.O);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player1, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.INVALID_TURN, result.getErrorCode());
        assertEquals("It is not your turn", result.getMessage());
    }

    // Test for wrong piece placed by P1
    @Test
    void validateMove_invalidMove_wrongPieceForPlayer1_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), board);
        GameMove testMove = new GameMove(Player1, new GridSpace(1, 1), new GridSpace(-1, -1), TicTacToePiece.O);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player1, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.ILLEGAL_MOVE, result.getErrorCode());
        assertEquals("You cannot place your opponent's piece", result.getMessage());
    }

    // Test for wrong piece placed by P2
    @Test
    void validateMove_invalidMove_wrongPieceForPlayer2_ticTacToe() {
        Piece[][] board = emptyTicTacToe();
        GameState testState = newGameState(GameType.TICTACTOE, ticTacToePlayers(), board);
        GameMove testMove = new GameMove(Player2, new GridSpace(1, 1), new GridSpace(-1, -1), TicTacToePiece.X);

        MoveValidationResult result = GameValidation.validateMove(GameType.TICTACTOE, testState, Player2, testMove);

        assertFalse(result.isValid());
        assertEquals(ValidationErrorCode.ILLEGAL_MOVE, result.getErrorCode());
        assertEquals("You cannot place your opponent's piece", result.getMessage());
    }




}
