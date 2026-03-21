package ca.ucalgary.seng300.network.message;

public interface MessageType {
    enum Auth implements MessageType {
        LOGIN_REQ, LOGIN_RES,
        SIGNUP_REQ, SIGNUP_RES
    }

    enum Lobby implements MessageType {
        LIST_LOBBIES_REQ, LIST_LOBBIES_RES,
        JOIN_LOBBY_REQ,   JOIN_LOBBY_RES
    }
}
