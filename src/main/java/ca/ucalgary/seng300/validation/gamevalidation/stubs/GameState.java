package ca.ucalgary.seng300.validation.gamevalidation.stubs;

import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.gamevalidation.enums.GamePiece;
import ca.ucalgary.seng300.platformcore.GameType;

import java.util.HashMap;

public class GameState {
    private GamePiece[][] gameBoard;
    private GameType gameType;
    private UserID[] playerIDs;
    private HashMap<UserID, GamePiece> playerIDToPiece;

    public GameState(GameType gameType, UserID[] playerIDs, HashMap<UserID, GamePiece> playerIDToPiece, GamePiece[][] gameBoard) {
        this.gameType = gameType;
        this.playerIDs = playerIDs;
        this.playerIDToPiece = playerIDToPiece;
        this.gameBoard = gameBoard;
    }

    public GamePiece[][] getGameBoard() { return gameBoard; }
    public GameType getGameType() { return gameType; }
    public UserID[] getPlayerIDs() { return playerIDs; }
    public HashMap<UserID, GamePiece> getPlayerIDToPiece() { return playerIDToPiece; }
}
