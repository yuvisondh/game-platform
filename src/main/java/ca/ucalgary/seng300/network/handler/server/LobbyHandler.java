package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Lobby.Res;
import ca.ucalgary.seng300.network.message.Payload.Lobby.Req;

public class LobbyHandler implements Handler<Req, Res> {
    @Override
    public Res handle(Req req) {
        return switch (req) {
            case Req.Join r -> LobbyHandler.joinLobbyHandler(r);
            case Req.List r -> LobbyHandler.listLobbiesHandler(r);
        };
    }

    private static Res.Join joinLobbyHandler(Req.Join join) { return null; }

    private static Res.List listLobbiesHandler(Req.List list) { return null; }
}

