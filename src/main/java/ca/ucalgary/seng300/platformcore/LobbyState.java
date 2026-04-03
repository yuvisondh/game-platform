package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;

public enum LobbyState implements Serializable {
    WAITING_FOR_PLAYERS,
    FULL,
    IN_GAME,
    GAME_OVER
}
