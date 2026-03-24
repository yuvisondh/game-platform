package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Lobby.Res;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.LobbyJoinResponse;
import ca.ucalgary.seng300.platformcore.LobbyManager;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.database.LobbyDatabase;
import ca.ucalgary.seng300.network.message.Payload.Lobby.Req;
import ca.ucalgary.seng300.network.message.Payload.Error;

public class LobbyHandler implements ServerHandler<Req, Res> {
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

    private Res joinLobbyHandler(Req.Join join) {
        LobbyManager lobbyManager = lobbyDatabase.getData();

        GameType gameType = join.gameType();
        String lobbyID = join.lobbyId();
        String playerID = join.playerId();
        String joinCode = join.joinCode();
        
        Player player = lobbyManager.getPlayer(gameType, lobbyID, playerID);
        LobbyJoinResponse res = lobbyManager.joinLobby(player, lobbyID, gameType, joinCode);
        if (res.success) {
            lobbyDatabase.save();
            return new Res.Join(res);
        }
        return new Error("Failed to join lobby: " + res.message);
    }

    private Res.List listLobbiesHandler(Req.List list) { return null; }

    private Res.Create createLobbyHandler(Req.Create create) { return null; }

    private Res.Chat chatMessageHandler(Req.Chat chat) {
        return new Res.Chat();
    }
}

