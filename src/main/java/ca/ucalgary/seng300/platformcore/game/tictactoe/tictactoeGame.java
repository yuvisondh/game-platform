package ca.ucalgary.seng300.platformcore.game.tictactoe;


import ca.ucalgary.seng300.platformcore.GameType;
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

    public tictactoeGame(int size, Player p1, Player p2) {
        super(size, size, p1, p2);
        state = State.ONGOING;

    }

    public void start() {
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
}
