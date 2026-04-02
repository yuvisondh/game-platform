package ca.ucalgary.seng300.platformcore.game.validationstubs;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Board;
import ca.ucalgary.seng300.platformcore.game.Piece;
import ca.ucalgary.seng300.platformcore.game.tictactoe.tictactoePiece;

import java.util.HashMap;

public class GameState {
    private Piece[][] gameBoard;
    private GameType gameType;
    private int[] playerIDs;
    private HashMap<Integer, tictactoePiece> playerIDToPiece;

    public GameState(GameType gameType, int[] playerIDs, HashMap<Integer, tictactoePiece> playerIDToPiece, Piece[][] gameBoard) {
        this.gameType = gameType;
        this.playerIDs = playerIDs;
        this.playerIDToPiece = playerIDToPiece;
        this.gameBoard = gameBoard;
    }

    public Piece[][] getGameBoard() { return gameBoard; }
    public GameType getGameType() { return gameType; }
    public int[] getPlayerIDs() { return playerIDs; }
    public HashMap<Integer, tictactoePiece> getPlayerIDToPiece() { return playerIDToPiece; }
}

