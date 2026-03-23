package gamePC.connect4;

import gamePC.Game;
import gamePC.Player;

public class connect4Game extends Game {
    private State state;

    public connect4Game(int rowSize, int colSize, Player p1, Player p2) {
        super(rowSize, colSize, p1, p2);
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
