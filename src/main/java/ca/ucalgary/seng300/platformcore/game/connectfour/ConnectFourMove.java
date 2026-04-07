package ca.ucalgary.seng300.platformcore.game.connectfour;

import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.GridSpace;
import ca.ucalgary.seng300.validation.account.records.UserID;

public class ConnectFourMove extends GameMove {
    public ConnectFourMove(GridSpace grid, UserID playerID, ConnectFourPiece piece) {
        super(playerID, grid, piece);
    }
}
