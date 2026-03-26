package ca.ucalgary.seng300.validation.gamevalidation;

import ca.ucalgary.seng300.validation.gamevalidation.enums.GamePiece;
import ca.ucalgary.seng300.validation.gamevalidation.enums.GameType;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
class GameValidationTest {
    /**
     * Test set-ups
     */
    private GameValidation gameValidation;

    // Creates an empty board for tests
    private GamePiece[][] emptyBoard(int rows, int columns) {
        GamePiece[][] board = new GamePiece[rows][columns];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                board[i][j] = GamePiece.EMPTY;
            }
        }
        return board;
    }

    // Initialized Player -> GamePiece hashmap for Tic-Tac-Toe for tests
    private HashMap<Integer, GamePiece> ticTacToePlayers() {
        HashMap<Integer, GamePiece> players = new HashMap<>();
        players.put(1, GamePiece.O);
        players.put(2, GamePiece.X);
        return players;
    }

    // Initialized Player -> GamePiece hashmap for Connect-4 for tests
    private HashMap<Integer, GamePiece> connect4Players() {
        HashMap<Integer, GamePiece> players = new HashMap<>();
        players.put(1, GamePiece.RED);
        players.put(2, GamePiece.YELLOW);
        return players;
    }

    // Initialized Game State for tests
    private GameState newGameState(GameType gameType, int[] playerIDs, HashMap<Integer, GamePiece> players, GamePiece[][] board) {
        return new GameState(gameType, playerIDs, players, board);
    }

    // Creates a new GameValidation object before each test for a fresh run
    @BeforeEach
    void testSetUp() {
        gameValidation = new GameValidation();
    }

    // TODO: CREATE BASIC TESTS LIKE VALID MOVES (FOR EACH GAME), OUT OF BOUNDS CHECKS, CHECKING FOR WINNER, VALID MOVE SEQUENCES, ETC
}
