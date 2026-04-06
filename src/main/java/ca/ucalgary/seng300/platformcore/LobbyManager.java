package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.Config;
import ca.ucalgary.seng300.validation.account.records.UserID;

import java.io.Serializable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class LobbyManager implements Serializable {
    private static LobbyManager instance = null;

    private HashMap<LobbyID, Lobby> lobbiesByID; // maps lobby ID to lobby

    private HashSet<String> usedJoinCodes;

    private LobbyManager() {
        lobbiesByID = new HashMap<>();
        usedJoinCodes = new HashSet<>();
    }

    public void reset() {
        lobbiesByID.clear();
        usedJoinCodes.clear();
    }

    public Boolean IsPlayerInLobby(LobbyID lobbyID, UserID playerId) {
        Lobby lobby = lobbiesByID.get(lobbyID);
        return lobby.hasPlayer(playerId);
    }

    public LobbyJoinResponse joinLobby(Player player, LobbyID lobbyID, String joinCode) {
        if (!lobbiesByID.containsKey(lobbyID)) {
            return new LobbyJoinResponse(false, "Lobby not found", LobbyResponseType.FAILURE);
        }
        Lobby lobby = lobbiesByID.get(lobbyID);
        return lobby.admitPlayer(player, joinCode);
    }

    public static LobbyManager getInstance() {
        if (instance == null) {
            instance = new LobbyManager();
        }
        return instance;
    }

    public Lobby newLobby(GameType game, int capacity){
        String joinCode = this.generateJoinCode();
        LobbyID ID = new LobbyID(game.toString() + UUID.randomUUID().toString());
        Lobby lobby = new Lobby(ID, game, capacity, joinCode);
        this.addLobby(lobby);
        this.addJoinCode(joinCode);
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

    public void addLobby(Lobby lobby) {
        lobbiesByID.put(lobby.getID(), lobby);
    }

    public void removeLobby(Lobby lobby) {
        if (lobbiesByID.containsKey(lobby.getID())) {
            lobbiesByID.remove(lobby.getID());
        }
        throw new IllegalArgumentException("Lobby not found: " + lobby.getID() +
                                           " for game type: " + lobby.getGameType());
    }

    public void addJoinCode(String joinCode) { usedJoinCodes.add(joinCode); }

    public Boolean validJoinCode(String joinCode) { return !usedJoinCodes.contains(joinCode); }

    public Boolean removeJoinCode(String joinCode) { return usedJoinCodes.remove(joinCode); }

    /**
     * generates join code with alphanumeric characters of length set by
     * joinCodeLength
     *
     * @return join code string
     */
    public String generateJoinCode() {
        StringBuilder newCode = new StringBuilder();
        char[] characters =
            "abcdefghijklmnopqrtstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray(); // all
                                                                                               // alphanumeric
                                                                                               // characters
                                                                                               // for join
                                                                                               // code
        while (true) {
            for (int i = 0; i < Config.JOIN_CODE_LENGTH; i++) {
                newCode.append(characters[Misc.random(0, characters.length)]);
            }
            if (this.validJoinCode(newCode.toString())) { // join code is not in lobby database, valid
                return newCode.toString();
            }
        }
    }

    /**
     * Cancels the rematch and redirects all players back to the dashboard, then
     * deletes the lobby.
     */
    public void cancelRematch(Lobby lobby) {
        for (Player player : lobby.getPlayers()) {
            player.redirectToDashboard();
        }
        this.removeLobby(lobby);
    }
}
