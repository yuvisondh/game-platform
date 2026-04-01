package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Lobby.Res;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.Lobby;
import ca.ucalgary.seng300.platformcore.LobbyJoinResponse;
import ca.ucalgary.seng300.platformcore.LobbyManager;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.Config;

import ca.ucalgary.seng300.database.LobbyDatabase;
import ca.ucalgary.seng300.network.message.Payload.Lobby.Req;
import ca.ucalgary.seng300.network.ClientContext;
import ca.ucalgary.seng300.network.ClientData;
import ca.ucalgary.seng300.network.message.Payload.Error;
import ca.ucalgary.seng300.validation.account.records.UserID;

public class LobbyHandler extends ServerHandler<Req, Res> {
    private final LobbyDatabase lobbyDatabase;
    private final ClientData clientData = ClientContext.get();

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

        GameType gameType   = join.gameType();
        String lobbyID      = join.lobbyId();
        String joinCode     = join.joinCode();

        Player player = clientData.getPlayer();
        LobbyJoinResponse res = lobbyManager.joinLobby(player, lobbyID, gameType, joinCode);
        if (res.success) {
            lobbyDatabase.save();
            return new Res.Join(res);
        }
        return new Error("Failed to join lobby: " + res.message);
    }

    private Res.List listLobbiesHandler(Req.List list) { return null; }

    private Res.Create createLobbyHandler(Req.Create create) {
        GameType gameType           = create.gameType();
        
        LobbyManager lobbyManager   = lobbyDatabase.getData();
        Lobby newLobby              = lobbyManager.newLobby(gameType, Config.DEFAULT_MAX_CAPACITY_LOBBY);
        Player player               = clientData.getPlayer();

        newLobby.addHost(player);
        lobbyManager.addLobby(newLobby);

        String lobbyID = newLobby.getID();
        String joinCode = newLobby.getJoinCode();
        
        lobbyDatabase.save();
        return new Res.Create(lobbyID, joinCode);
    }

    private Res.Chat chatMessageHandler(Req.Chat chat) {
        return new Res.Chat();
    }
}

