package ca.ucalgary.seng300.network.message;

import java.io.Serializable;

public interface Payload extends Serializable {

    interface Auth extends Payload {
        record LoginReq(String username, String password) implements Auth {}
        record LoginRes(String token) implements Auth {}
        record LogoutReq(String token) implements Auth {}
        record LogoutRes() implements Auth {}
        record SignupReq(String username, String password) implements Auth {}
        record SignupRes() implements Auth {}
    }

    interface Lobby extends Payload {
        record JoinLobbyReq(String lobbyId) implements Lobby {}
        record JoinLobbyRes() implements Lobby {}
        record ListLobbiesReq() implements Lobby {}
        record ListLobbiesRes(String[] lobbyID) implements Lobby {}
    }

    record Error(String message) implements Payload {}
}
