package ca.ucalgary.seng300.platformcore.game.tictactoe;

import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.GridSpace;
import ca.ucalgary.seng300.validation.account.records.UserID;

public class TicTacToeMove extends GameMove {
    public TicTacToeMove(GridSpace grid, UserID playerID, TicTacToePiece piece) {
        super(playerID, grid, piece);
    }
}
