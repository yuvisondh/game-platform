package ca.ucalgary.seng300.platformcore.game.tictactoe;


import ca.ucalgary.seng300.platformcore.game.Game;
import ca.ucalgary.seng300.platformcore.game.Player;

public class tictactoeGame extends Game {
    private State state;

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
