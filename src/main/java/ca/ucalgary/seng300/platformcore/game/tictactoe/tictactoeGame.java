package ca.ucalgary.seng300.platformcore.game.tictactoe;


import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Board;
import ca.ucalgary.seng300.platformcore.game.Game;
import ca.ucalgary.seng300.platformcore.game.Player;

import java.util.HashMap;
import java.util.concurrent.SynchronousQueue;

public class tictactoeGame extends Game {
    private State state;
    private Player currentPlayer;
    private final HashMap<Integer, tictactoePiece> playerPieceMapping = new HashMap<>();

    private final GameValidation validator = new GameValidation();
    private GameState gameState;
    private final GameType gameType = GameType.TICTACTOE;

    private final SynchronousQueue<String> moveChanges = new SynchronousQueue<>();

    public tictactoeGame(int rowSize, int colSize, Player p1, Player p2) {
        super(
                rowSize < 1 ? 3 : rowSize,
                colSize < 1 ? 3 : colSize,
                p1,
                p2
        );
        clear();
        state = State.ONGOING;
        currentPlayer = p1;
        playerPieceMapping.put(p1.getID(), tictactoePiece.X);
        playerPieceMapping.put(p2.getID(), tictactoePiece.O);
        gameState = new GameState(gameType, new int[]{p1.getID(), p2.getID()}, playerPieceMapping, board);
    }

    public void start() {
        //
    }

    private void clear() {
        for (int i = 0; i < getRowSize(); i++) {
            for (int j = 0; j < getColSize(); j++) {
                board.updateCell(i,j,tictactoePiece.EMPTY);
            }
        }
    }

    public void handleMove(){

    }

    public void handleMoveError(){

    }

    public void quit() {
        //
    }

    public void finish() {
        //
    }

    public Player getCurrentPlayer() {

    }

    private void switchPlayer() {

    }
}
