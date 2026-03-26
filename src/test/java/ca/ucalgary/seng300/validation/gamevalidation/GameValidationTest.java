package ca.ucalgary.seng300.validation.gamevalidation;

import ca.ucalgary.seng300.validation.gamevalidation.enums.GamePiece;
import ca.ucalgary.seng300.validation.gamevalidation.enums.GameType;
import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
class GameValidationTest {

    private GameValidation gameValidation;

    private GamePiece[][] emptyBoard(int rows, int columns) {
        GamePiece[][] board = new GamePiece[rows][columns];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                board[i][j] = GamePiece.EMPTY;
            }
        }
        return board;
    }

    private HashMap<Integer, GamePiece> ticTacToePlayers() {
        HashMap<Integer, GamePiece> players = new HashMap<>();
        players.put(1, GamePiece.O);
        players.put(2, GamePiece.X);
        return players;
    }

    private HashMap<Integer, GamePiece> connect4Players() {
        HashMap<Integer, GamePiece> players = new HashMap<>();
        players.put(1, GamePiece.RED);
        players.put(2, GamePiece.YELLOW);
        return players;
    }

    private GameState newGameState(GameType gameType, int[] playerIDs, HashMap<Integer, GamePiece> players, GamePiece[][] board) {
        return new GameState(gameType, playerIDs, players, board);
    }

    @BeforeEach
    void testSetUp() {
        gameValidation = new GameValidation();
    }

    // TODO: CREATE BASIC TESTS LIKE VALID MOVES (FOR EACH GAME), OUT OF BOUNDS CHECKS, CHECKING FOR WINNER, VALID MOVE SEQUENCES, ETC
}
