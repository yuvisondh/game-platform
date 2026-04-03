package ca.ucalgary.seng300.validation.gamevalidation.stubs;

import ca.ucalgary.seng300.platformcore.game.Piece;
import ca.ucalgary.seng300.platformcore.GameType;

import java.util.HashMap;

public class GameState {
    private Piece[][] gameBoard;
    private GameType gameType;
    private String[] playerIDs;
    private HashMap<String, Piece> playerIDToPiece;

    public GameState(GameType gameType, String[] playerIDs, HashMap<String, Piece> playerIDToPiece, Piece[][] gameBoard) {
        this.gameType = gameType;
        this.playerIDs = playerIDs;
        this.playerIDToPiece = playerIDToPiece;
        this.gameBoard = gameBoard;
    }

    public Piece[][] getGameBoard() { return gameBoard; }
    public GameType getGameType() { return gameType; }
    public String[] getPlayerIDs() { return playerIDs; }
    public HashMap<String, Piece> getPlayerIDToPiece() { return playerIDToPiece; }
}
