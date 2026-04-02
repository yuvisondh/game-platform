package ca.ucalgary.seng300.platformcore.game.tictactoe;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.game.tictactoe.tictactoeGame;
import ca.ucalgary.seng300.platformcore.game.tictactoe.tictactoeMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TicTacToeGameTest {

    private tictactoeGame game;
    private Player p1;
    private Player p2;

    @BeforeEach
    void setUp() {
        p1 = new Player("13");
        p2 = new Player("22");
        game = new tictactoeGame(3,3,p1,p2);
    }

    //Test for valid move
    @Test
    void testValidMove() {
        tictactoeMove move = new tictactoeMove(0,0, "13");
        game.receiveData(move);
        assertNull(game.hasWin());
    }
}
