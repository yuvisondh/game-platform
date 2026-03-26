package main.java.ca.ucalgary.seng300.gamePC.connect4;

import main.java.ca.ucalgary.seng300.gamePC.Game;
import main.java.ca.ucalgary.seng300.gamePC.Player;
import main.java.ca.ucalgary.seng300.gamePC.connect4.connect4Piece;
import main.java.ca.ucalgary.seng300.gamePC.connect4.State;


import java.util.HashMap;

public class connect4Game extends Game {
    private State state;
    private Player current;
    private final HashMap<Integer, connect4Piece> playerPieceMapping = new HashMap<>(); //Should be Integer ID to Piece

    private GameValidation validator;
    private GameState gameState;
    private final GameType gameType = CONNECT_4;
    private MoveValidationResult mvr;
    private WinValidationResult wvr;
    private GridSpace destination;
    private GridSpace origin = new GridSpace(0,0);
    private GameMove move;

    public connect4Game(int rowSize, int colSize, Player p1, Player p2) {
        super(
                rowSize < 1 ? 6 : rowSize,
                colSize < 1 ? 7 : colSize,
                p1,
                p2
        );
        clear();
        state = State.ONGOING;
        current = p1;
        playerPieceMapping.put(p1.getID(), connect4Piece.RED);
        playerPieceMapping.put(p2.getID(), connect4Piece.YELLOW);

        gameState = new GameState(gameType, players, playerPieceMapping, board); // again should be player IDs
    }

    public void start() {
        int moveCol;
        while (state == State.ONGOING) {
            current = getCurrentPlayer();
            moveCol = getMove();

            destination = new GridSpace(0, moveCol);
            move = new GameMove(current, destination, origin, playerPieceMapping.get(current.getID())); //player ID instead of current player
            mvr = validator.validateMove(gameType, gameState, current.getID(), move); //player ID required

            if (! mvr.isValid()) {
                handleMoveError(mvr);
                continue;
            }

            int i = 0;
            while (i < getRowSize() - 1 && board.getCellPiece(i, moveCol) == connect4Piece.EMPTY) i++;
            board.updateCell(i, moveCol, playerPieceMapping.get(current.getID()));

            wvr = validator.validateWin(gameState, playerPieceMapping);
            if (wvr.hasWinner()) {
                finish();
                // state = ...
            }
        }
    }

    public void handleMoveError(MoveValidationResult mvr) {
        // forward errorCode to UI
    }

    private void clear() {
        for (int i = 0; i < getRowSize(); i++) {
            for (int j = 0; j < getColSize(); j++) {
                board.updateCell(i,j,connect4Piece.EMPTY);
            }
        }
    }

    public void quit() {
        //
    }

    public void finish() {
        //
    }

    public int getMove() { // stub, need info from ui
        //
    }

    public Player getCurrentPlayer() {
        return current;
    }

    private void switchPlayer() {
        if (current == players[0]) current = players[1];
        else current = players[0];
    }
}
