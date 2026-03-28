package ca.ucalgary.seng300.platformcore.game.tictactoe;


import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.game.Game;
import ca.ucalgary.seng300.platformcore.game.Player;
import ca.ucalgary.seng300.platformcore.game.validationstubs.*;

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
        while (state == State.ONGOING) {
            currentPlayer = getCurrentPlayer();

            //check if player has quit.
            if (state == State.QUIT) {
                quit();
                break;
            }

            int[] moveCoords = getMove();
            GridSpace destination = new GridSpace(moveCoords[0], moveCoords[1]);
            GridSpace origin = new GridSpace(0,0);
            GameMove move = new GameMove(currentPlayer.getID(), destination, origin, playerPieceMapping.get(currentPlayer.getID()));

            MoveValidationResult mvr = validator.validateMove(gameType, gameState, currentPlayer.getID(), move);

            if (!mvr.isValid()){
                handleMoveError(mvr);
                continue; //ask for another move and don't switch player
            }

            //applying move to board.
            board.updateCell(moveCoords[0], moveCoords[1],
                    playerPieceMapping.get(currentPlayer.getID()));

            //updating game state after move is applied.
            gameState = new GameState(gameType, new int[]{players[0].getID(), players[1].getID()}, playerPieceMapping, board);

            //check for win after move is applied.
            WinValidationResult wvr = validator.validateWin(gameState, playerPieceMapping);
            if (wvr.hasWinner()) {
                finish();
                break;
            }

            if (isBoardFull()){ //validation method
                state = state.DRAW;
                break;
            }

            switchPlayer();
        }
        }



    private int[] getMove() {
        //TODO: get actual row and col from UI via SynchronousQueue
        return new int[]{0,0};
    }

    private void clear() {
        for (int i = 0; i < getRowSize(); i++) {
            for (int j = 0; j < getColSize(); j++) {
                board.updateCell(i,j,tictactoePiece.EMPTY);
            }
        }
    }

    public void handleMoveError(MoveValidationResult mvr) {
        onMoveError.accept(mvr.getErrorCode());
    }

    public void quit() {
        state = State.QUIT;
    }

    public void finish() {
      if (playerPieceMapping.get(wvr.getWinnerID()) == tictactoePiece.X){
          state = State.X_WON;
      }
      else {
          state = State.O_WON;
      }
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    private void switchPlayer() {
        if (currentPlayer == players[0]) {
            currentPlayer = players[1];
        }
        else {
            currentPlayer = players[0];
        }
    }
}
