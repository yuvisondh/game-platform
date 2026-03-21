package ca.ucalgary.seng300.network.handler;

import ca.ucalgary.seng300.network.message.Payload;

public class LobbyHandler {
    public static Payload handle(Payload.Lobby payload) {
        return switch (payload) {
            case Payload.Lobby.JoinLobbyReq     req -> LobbyHandler.joinLobbyHandler(req);
            case Payload.Lobby.ListLobbiesReq   req -> LobbyHandler.listLobbiesHandler(req);
            default -> throw new IllegalArgumentException("Unknown Auth payload type: " + payload.getClass());
        };
    }

    private static Payload.Lobby.JoinLobbyRes joinLobbyHandler(Payload.Lobby.JoinLobbyReq join) { return null; }

    private static Payload.Lobby.ListLobbiesRes listLobbiesHandler(Payload.Lobby.ListLobbiesReq list) { return null; }
}

