package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Lobby.Res;
import ca.ucalgary.seng300.database.LobbyDatabase;
import ca.ucalgary.seng300.network.message.Payload.Lobby.Req;

public class LobbyHandler implements Handler<Req, Res> {
    private final LobbyDatabase lobbyDatabase;

    public LobbyHandler(LobbyDatabase lobbyDatabase) {
        this.lobbyDatabase = lobbyDatabase;
    }
    
    @Override
    public Res handle(Req req) {
        return switch (req) {
            case Req.Join r     -> joinLobbyHandler(r);
            case Req.List r     -> listLobbiesHandler(r);
            case Req.Create r   -> createLobbyHandler(r);
            case Req.Chat r     -> chatMessageHandler(r);
        };
    }

    private Res.Join joinLobbyHandler(Req.Join join) { return null; }

    private Res.List listLobbiesHandler(Req.List list) { return null; }

    private Res.Create createLobbyHandler(Req.Create create) { return null; }

    private Res.Chat chatMessageHandler(Req.Chat chat) {
        return new Res.Chat();
    }
}

