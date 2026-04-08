package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.Config;
import ca.ucalgary.seng300.validation.account.records.UserID;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class LobbyManager implements Serializable {
    private static LobbyManager instance = null;

    private HashMap<LobbyID, Lobby> lobbiesByID;
    private HashMap<String, Lobby> lobbiesByJoinCode;

    private LobbyManager() {
        lobbiesByID = new HashMap<>();
        lobbiesByJoinCode = new HashMap<>();
    }

    public void reset() {
        lobbiesByID.clear();
        lobbiesByJoinCode.clear();
    }

    public Boolean IsPlayerInLobby(LobbyID lobbyID, UserID playerId) {
        Lobby lobby = lobbiesByID.get(lobbyID);
        return lobby != null && lobby.hasPlayer(playerId);
    }

    public LobbyJoinResponse joinLobby(Player player, LobbyID lobbyID, String joinCode) {
        if (lobbyID != null && !lobbiesByID.containsKey(lobbyID)) {
            return new LobbyJoinResponse(false, "Lobby not found", LobbyResponseType.FAILURE);
        }
        if (!joinCode.isEmpty() && !lobbiesByJoinCode.containsKey(joinCode)) {
            return new LobbyJoinResponse(false, "Lobby not found", LobbyResponseType.FAILURE);
        }
        if (lobbyID == null && joinCode.isEmpty()) {
            return new LobbyJoinResponse(false, "ID or Join Code Required", LobbyResponseType.FAILURE);
        }

        Lobby lobby = (lobbyID == null)
                ? lobbiesByJoinCode.get(joinCode)
                : lobbiesByID.get(lobbyID);

        return lobby.admitPlayer(player, joinCode);
    }

    public static LobbyManager getInstance() {
        if (instance == null) {
            instance = new LobbyManager();
        }
        return instance;
    }

    public Lobby newLobby(GameType game, int capacity) {
        String joinCode = this.generateJoinCode();
        LobbyID ID = new LobbyID(game.toString() + UUID.randomUUID());
        Lobby lobby = new Lobby(ID, game, capacity, joinCode);
        this.addLobby(lobby);
        return lobby;
    }

    public Player getPlayer(GameType gameType, LobbyID lobbyID, UserID playerID) {
        if (!lobbiesByID.containsKey(lobbyID)) {
            throw new IllegalArgumentException("Lobby not found: " + lobbyID + " for game type: " + gameType);
        }
        Lobby lobby = lobbiesByID.get(lobbyID);
        return lobby.getPlayer(playerID);
    }

    public Lobby getLobby(LobbyID lobbyID) {
        if (!lobbiesByID.containsKey(lobbyID)) {
            throw new IllegalArgumentException("Lobby not found: " + lobbyID);
        }
        return lobbiesByID.get(lobbyID);
    }

    public List<Lobby> getLobbies() {
        return new ArrayList<>(lobbiesByID.values());
    }

    public void addLobby(Lobby lobby) {
        lobbiesByID.put(lobby.getID(), lobby);
        lobbiesByJoinCode.put(lobby.getJoinCode(), lobby);
    }

    public void removeLobby(Lobby lobby) {
        if (!lobbiesByID.containsKey(lobby.getID())) {
            throw new IllegalArgumentException("Lobby not found: " + lobby.getID());
        }
        lobbiesByID.remove(lobby.getID());
        lobbiesByJoinCode.remove(lobby.getJoinCode());
    }

    public Boolean validJoinCode(String joinCode) {
        return !lobbiesByJoinCode.containsKey(joinCode);
    }

    public String generateJoinCode() {
        char[] characters =
                "abcdefghijklmnopqrtstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();

        while (true) {
            StringBuilder newCode = new StringBuilder();
            for (int i = 0; i < Config.JOIN_CODE_LENGTH; i++) {
                newCode.append(characters[Misc.random(0, characters.length)]);
            }
            if (this.validJoinCode(newCode.toString())) {
                return newCode.toString();
            }
        }
    }

    public void cancelRematch(Lobby lobby) {
        for (Player player : lobby.getPlayers()) {
            player.redirectToDashboard();
        }
        this.removeLobby(lobby);
    }
}