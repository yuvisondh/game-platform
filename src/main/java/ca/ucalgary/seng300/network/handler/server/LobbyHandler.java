package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.platformcore.LobbyID;
import ca.ucalgary.seng300.network.message.Payload.Lobby.Res;
import ca.ucalgary.seng300.network.message.Payload.Lobby.Req;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.LobbyRoom;
import ca.ucalgary.seng300.platformcore.LobbyJoinResponse;
import ca.ucalgary.seng300.platformcore.LobbyManager;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.Config;

import ca.ucalgary.seng300.database.LobbyDatabase;
import ca.ucalgary.seng300.network.ClientData;
import ca.ucalgary.seng300.network.message.Payload.Error;

public class LobbyHandler extends ServerHandler<Req, Res> {
    private final LobbyDatabase lobbyDatabase;

    public LobbyHandler(LobbyDatabase lobbyDatabase) {
        this.lobbyDatabase = lobbyDatabase;
    }
    
    @Override
    public Res handle(Req req, ClientData clientData) {
        return switch (req) {
            case Req.Join r         -> joinLobbyHandler(r, clientData);
            case Req.List r         -> listLobbiesHandler(r);
            case Req.Create r       -> createLobbyHandler(r, clientData);
            case Req.Chat r         -> chatMessageHandler(r, clientData);
            case Req.Start r        -> startLobbyHandler(r, clientData);
        };
    }

    private Res joinLobbyHandler(Req.Join join, ClientData clientData) {
        LobbyManager lobbyManager = lobbyDatabase.getData();

        LobbyID lobbyID      = join.lobbyId();
        String joinCode     = join.joinCode();

        Player player = clientData.getPlayer();
        LobbyJoinResponse res = lobbyManager.joinLobby(player, lobbyID, joinCode);
        LobbyRoom lobby = null;
        if (lobbyID != null) {
            lobby = lobbyManager.getLobby(lobbyID);
        } else {
            lobby = lobbyManager.getLobbyByJoinCode(joinCode);
        }
        if (res.success) {
            lobbyDatabase.save();
            return new Res.Join(player.getID(), lobby, res);
        }
        return new Error("Failed to join lobby: " + res.message);
    }

    private Res.List listLobbiesHandler(Req.List list) { return null; }

    private Res.Create createLobbyHandler(Req.Create create, ClientData clientData) {
        GameType gameType           = create.gameType();
        
        LobbyManager lobbyManager   = lobbyDatabase.getData();
        LobbyRoom newLobby              = lobbyManager.newLobby(gameType, Config.DEFAULT_MAX_CAPACITY_LOBBY);
        Player player               = clientData.getPlayer();

        newLobby.addHost(player);
        lobbyManager.addLobby(newLobby);
        
        lobbyDatabase.save();
        return new Res.Create(newLobby);
    }

    private Res.Chat chatMessageHandler(Req.Chat chat, ClientData clientData) {
        Player player = clientData.getPlayer();
        return new Res.Chat(player.getID(), chat.message());
    }

    private Res startLobbyHandler(Req.Start start, ClientData clientData) {
        Player player = clientData.getPlayer();
        LobbyManager lobbyManager = lobbyDatabase.getData();
        LobbyRoom lobby = lobbyManager.getLobby(player.getLobbyId());

        if (lobby == null) {
            return new Error("Player is not in a lobby");
        }
        if (!lobby.hostStart(player.getID())) {
            return new Error("Failed to start lobby. Ensure you are the host and all players are ready. (at least 2 players in the lobby)");
        }

        lobbyDatabase.save();
        return new Res.Start();
    }
}

