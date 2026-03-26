package main.java.ca.ucalgary.seng300.platformcore.game.tictactoe;

import gamePC.Game;
import gamePC.Player;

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
