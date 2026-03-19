package ca.ucalgary.seng300.validation.gamevalidation;

import java.util.HashMap;

public class GameValidation {

    public MoveValidationResult validateMove(GameType gameType, GameState gameState, int currentPlayerID, GameMove move) {
        // TODO check bounds
        // TODO check occupancy
        // TODO game specific result (check gravity for c4 but for ttt it will just be the result
        return null; // Placeholder / TODO

    }

    private boolean isWithinBounds(GameState gameState, GameMove move){
        //TODO
        return false;
    }

    private boolean isCellOccupied(GameState gameState, GameMove move){
        //TODO
        return false;
    }

    private MoveValidationResult validateConnect4Gravity(GameState gameState, GameMove move){
        //TODO
        return null;
    }

    public WinValidationResult validateWin(GameState gameState, HashMap<Integer, GamePiece> playerIDToPiece) {
        // TODO determine which game rule to apply based on gamestate
        return null;

    }
    private WinValidationResult checkTicTacToeWin(GameState gameState, HashMap<Integer, GamePiece> playerIDToPiece) {
        // TODO check row n columns
        // TODO check diagonals
        return null;
    }
    private WinValidationResult checkConnect4Win(GameState gameState, HashMap<Integer, GamePiece> playerIDToPiece) {
        // TODO check winning conditions
        return null;
    }

    private int getPlayerFromPiece(GamePiece gamePiece, HashMap<Integer, GamePiece> playerIDToPiece) {
        //TODO find player id associated with player
        return 0;
    }
}
