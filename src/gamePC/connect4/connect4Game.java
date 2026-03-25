package gamePC.connect4;

import gamePC.Game;
import gamePC.Player;

import java.util.HashMap;

public class connect4Game extends Game {
    private State state;
    private Player current;
    private final HashMap<Player, connect4Piece> playerPieceMapping = new HashMap<>(); //Should be Integer ID to Piece

    private GameValidation validator;
    private GameState gameState;
    private final GameType gameType = CONNECT_4;
    private MoveValidationResult mvr;
    private WinValidationResult wvr;
    private GridSpace destination;
    private GridSpace origin;
    private GameMove move;

    public connect4Game(int rowSize, int colSize, Player p1, Player p2) {
        super(rowSize, colSize, p1, p2);
        state = State.ONGOING;
        current = p1;
        playerPieceMapping.put(p1, connect4Piece.RED);
        playerPieceMapping.put(p2, connect4Piece.YELLOW);

        for (int i = 0; i < rowSize; i++) {
            for (int j = 0; j < colSize; j++) {
                board.updateCell(i,j,connect4Piece.EMPTY);
            }
        }

        gameState = new GameState(gameType, players, playerPieceMapping, board); // again should be player IDs
    }

    public void start() {
        int moveCol;
        while (state == State.ONGOING) {
            current = getCurrentPlayer();
            moveCol = getMove();

            origin = new GridSpace(0, 0); // I dont know why we even need this
            destination = new GridSpace(0, moveCol);
            move = new GameMove(current, destination, origin, playerPieceMapping.get(current)); //player ID instead of current player
            mvr = validator.validateMove(gameType, gameState, current, move); //player ID required

            if (! mvr.isValid()) {
                handleMoveError(mvr);
            }

            int i = 0;
            while (i < getRowSize() - 1 && board.getCellPiece(i, moveCol) == connect4Piece.EMPTY) i++;
            board.updateCell(i, moveCol, playerPieceMapping.get(current));

            wvr = validator.validateWin(gameState, playerPieceMapping);
            if (wvr.hasWinner()) {
                finish();
                // state = ...
            }
        }
    }

    public void handleMoveError(MoveValidationResult mvr) {
        //
    }

    private void clear() {
        //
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
