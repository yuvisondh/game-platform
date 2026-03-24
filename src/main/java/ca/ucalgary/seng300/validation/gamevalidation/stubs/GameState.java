package ca.ucalgary.seng300.validation.gamevalidation.stubs;

import ca.ucalgary.seng300.validation.gamevalidation.enums.GamePiece;
import ca.ucalgary.seng300.validation.gamevalidation.enums.GameType;

import java.util.HashMap;

public class GameState {
    private GamePiece[][] gameBoard;
    private GameType gameType;
    private int[] playerIDs;
    private HashMap<Integer, GamePiece> playerIDToPiece;

    public GameState(GameType gameType, int[] playerIDs, HashMap<Integer, GamePiece> playerIDToPiece, GamePiece[][] gameBoard) {
        this.gameType = gameType;
        this.playerIDs = playerIDs;
        this.playerIDToPiece = playerIDToPiece;
        this.gameBoard = gameBoard;
    }

    public GamePiece[][] getGameBoard() { return gameBoard; }
    public GameType getGameType() { return gameType; }
    public int[] getPlayerIDs() { return playerIDs; }
    public HashMap<Integer, GamePiece> getPlayerIDToPiece() { return playerIDToPiece; }
}
