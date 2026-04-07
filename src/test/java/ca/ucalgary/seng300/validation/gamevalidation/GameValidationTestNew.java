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




}
