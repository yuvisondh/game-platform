package ca.ucalgary.seng300.platformcore.game;

import java.io.Serializable;

public enum GameStatus implements Serializable {
    ONGOING,
    PLAYER_ONE_WON,
    PLAYER_TWO_WON,
    DRAW,
    QUIT
}
