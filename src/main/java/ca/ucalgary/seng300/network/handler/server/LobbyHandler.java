package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.Config;
import ca.ucalgary.seng300.database.LobbyDatabase;
import ca.ucalgary.seng300.network.ClientData;
import ca.ucalgary.seng300.network.message.Payload;
import ca.ucalgary.seng300.network.message.Payload.Error;
import ca.ucalgary.seng300.network.message.Payload.Lobby.Req;
import ca.ucalgary.seng300.network.message.Payload.Lobby.Res;
import ca.ucalgary.seng300.platformcore.Lobby;
import ca.ucalgary.seng300.platformcore.LobbyID;
import ca.ucalgary.seng300.platformcore.LobbyJoinResponse;
import ca.ucalgary.seng300.platformcore.LobbyManager;
import ca.ucalgary.seng300.platformcore.LobbyState;
import ca.ucalgary.seng300.platformcore.Player;

import java.util.List;

public class LobbyHandler extends ServerHandler<Req, Res> {
    private final LobbyDatabase lobbyDatabase;

    public LobbyHandler(LobbyDatabase lobbyDatabase) {
        this.lobbyDatabase = lobbyDatabase;
    }

    @Override
    public Res handle(Req req, ClientData clientData) {
        return switch (req) {
            case Req.Join r            -> joinLobbyHandler(r, clientData);
            case Req.List r            -> listLobbiesHandler(r);
            case Req.Create r          -> createLobbyHandler(r, clientData);
            case Req.Chat r            -> chatMessageHandler(r, clientData);
            case Req.Leave r           -> leaveLobbyHandler(clientData);
            case Req.StartGame r       -> startGameHandler(clientData);
            case Req.Rematch r         -> rematchHandler(clientData);
            case Req.ReturnLobby r     -> returnLobbyHandler(clientData);
            case Req.ReturnDashboard r -> returnDashboardHandler(clientData);
        };
    }

    private Res joinLobbyHandler(Req.Join join, ClientData clientData) {
        LobbyManager lobbyManager = lobbyDatabase.getData();
        Player player = clientData.getPlayer();

        if (player == null) {
            return new Error("Player not found. Please log in first.");
        }

        LobbyID lobbyID = join.lobbyId();
        String joinCode = join.joinCode();

        LobbyJoinResponse res = lobbyManager.joinLobby(player, lobbyID, joinCode);
        if (!res.success) {
            return new Error("Failed to join lobby: " + res.message);
        }

        lobbyDatabase.save();
        return new Res.Join(player.getID(), res);
    }

    private Res.List listLobbiesHandler(Req.List list) {
        LobbyManager lobbyManager = lobbyDatabase.getData();

        LobbyID[] lobbyIds = lobbyManager.getLobbies().stream()
                .filter(lobby -> lobby.getState() == LobbyState.WAITING_FOR_PLAYERS)
                .map(Lobby::getID)
                .toArray(LobbyID[]::new);

        return new Res.List(lobbyIds);
    }

    private Res createLobbyHandler(Req.Create create, ClientData clientData) {
        LobbyManager lobbyManager = lobbyDatabase.getData();
        Player player = clientData.getPlayer();

        if (player == null) {
            return new Error("Player not found. Please log in first.");
        }

        Lobby newLobby = lobbyManager.newLobby(create.gameType(), Config.DEFAULT_MAX_CAPACITY_LOBBY);
        newLobby.addHost(player);

        lobbyDatabase.save();
        return new Res.Create(newLobby.getID(), newLobby.getJoinCode());
    }

    private Res chatMessageHandler(Req.Chat chat, ClientData clientData) {
        Player player = clientData.getPlayer();
        if (player == null) {
            return new Error("Player not found.");
        }
        return new Res.Chat(player.getID(), chat.message());
    }

    private Res leaveLobbyHandler(ClientData clientData) {
        Player player = clientData.getPlayer();
        if (player == null || player.getLobbyId() == null) {
            return new Error("Player is not in a lobby.");
        }

        LobbyManager manager = lobbyDatabase.getData();
        Lobby lobby = manager.getLobby(player.getLobbyId());
        lobby.removePlayer(player);

        lobbyDatabase.save();
        return new Res.Leave();
    }

    private Res startGameHandler(ClientData clientData) {
        Player player = clientData.getPlayer();
        if (player == null || player.getLobbyId() == null) {
            return new Error("Player is not in a lobby.");
        }

        LobbyManager manager = lobbyDatabase.getData();
        Lobby lobby = manager.getLobby(player.getLobbyId());
        lobby.startGame();

        lobbyDatabase.save();
        return new Res.GameStarted();
    }

    private Res rematchHandler(ClientData clientData) {
        Player player = clientData.getPlayer();
        if (player == null || player.getLobbyId() == null) {
            return new Error("Player is not in a lobby.");
        }

        LobbyManager manager = lobbyDatabase.getData();
        Lobby lobby = manager.getLobby(player.getLobbyId());

        lobby.requestRematch(player);
        lobbyDatabase.save();

        if (lobby.getState() == LobbyState.IN_GAME) {
            return new Res.AllReady();
        }

        return new Res.RematchVote(player.getID());
    }

    private Res returnLobbyHandler(ClientData clientData) {
        Player player = clientData.getPlayer();
        if (player == null || player.getLobbyId() == null) {
            return new Error("Player is not in a lobby.");
        }

        LobbyManager manager = lobbyDatabase.getData();
        Lobby lobby = manager.getLobby(player.getLobbyId());

        lobby.returnLobby(player);
        lobbyDatabase.save();
        return new Res.ReturnedLobby();
    }

    private Res returnDashboardHandler(ClientData clientData) {
        Player player = clientData.getPlayer();
        if (player == null || player.getLobbyId() == null) {
            return new Error("Player is not in a lobby.");
        }

        LobbyManager manager = lobbyDatabase.getData();
        Lobby lobby = manager.getLobby(player.getLobbyId());

        lobby.returnDashboard(player);
        lobbyDatabase.save();
        return new Res.ReturnedDashboard();
    }
}