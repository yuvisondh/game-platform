package ca.ucalgary.seng300.network.message;

import ca.ucalgary.seng300.network.handler.*;

public class MessageRouter {
    public Payload route(Payload payload) {
        return switch (payload) {
            case Payload.Auth  auth  -> AuthHandler.handle(auth);
            case Payload.Lobby lobby -> LobbyHandler.handle(lobby);
            case Payload.Error err   -> ErrorHandler.handle(err);
            default -> throw new IllegalArgumentException("Unknown payload type: " + payload.getClass());
        };
    }
}
