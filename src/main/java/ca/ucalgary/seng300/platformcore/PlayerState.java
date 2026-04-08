package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;

public enum PlayerState implements Serializable {
    DASHBOARD,
    IN_LOBBY,
    READY_FOR_MATCH,
    IN_GAME,
    POST_GAME
}

