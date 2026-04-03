package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.Config;
import ca.ucalgary.seng300.validation.account.records.UserID;

import java.io.Serializable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class LobbyManager implements Serializable {
    private static LobbyManager instance = null;

    /**
     * A HashMap that maps each GameType to another HashMap, which maps lobby IDs
     * to Lobby instances.
     */
    private HashMap<GameType, HashMap<String, Lobby>> lobbiesByGameType;

    private HashSet<String> usedJoinCodes;

    private LobbyManager() {
        lobbiesByGameType = new HashMap<>();
        usedJoinCodes = new HashSet<>();
    }

    public void reset() {
        lobbiesByGameType.clear();
        usedJoinCodes.clear();
    }

    public Boolean IsPlayerInLobby(String lobbyID, UserID playerId) {
        for (HashMap<String, Lobby> lobbies : lobbiesByGameType.values()) {
            if (lobbies.containsKey(lobbyID)) {
                Lobby lobby = lobbies.get(lobbyID);
                return lobby.hasPlayer(playerId);
            }
        }
        return false;
    }

    public LobbyJoinResponse joinLobby(Player player, String lobbyID, GameType gameType, String joinCode) {
        if (!lobbiesByGameType.containsKey(gameType) || !lobbiesByGameType.get(gameType).containsKey(lobbyID)) {
            return new LobbyJoinResponse(false, "Lobby not found", LobbyResponseType.FAILURE);
        }
        Lobby lobby = lobbiesByGameType.get(gameType).get(lobbyID);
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
        String ID = game.toString() + UUID.randomUUID().toString();
        Lobby lobby = new Lobby(ID, game, capacity, joinCode);
        this.addLobby(lobby);
        this.addJoinCode(joinCode);
        return lobby;
    }

    public Player getPlayer(GameType gameType, String lobbyID, UserID playerID) {
        if (!lobbiesByGameType.containsKey(gameType) || !lobbiesByGameType.get(gameType).containsKey(lobbyID)) {
            throw new IllegalArgumentException("Lobby not found: " + lobbyID + " for game type: " + gameType);
        }
        Lobby lobby = lobbiesByGameType.get(gameType).get(lobbyID);
        return lobby.getPlayer(playerID);
    }

    public void addLobby(Lobby lobby) {
        lobbiesByGameType.putIfAbsent(lobby.getGameType(), new HashMap<>());
        lobbiesByGameType.get(lobby.getGameType()).put(lobby.getID(), lobby);
    }

    public void removeLobby(Lobby lobby) {
        if (lobbiesByGameType.containsKey(lobby.getGameType())) {
            lobbiesByGameType.get(lobby.getGameType()).remove(lobby.getID());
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
