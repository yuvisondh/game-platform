package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.Config;

import java.io.Serializable;
import java.util.HashMap;
import java.util.HashSet;

public class LobbyDatabase implements Serializable {
    private static LobbyDatabase instance = null;

    /**
     * A HashMap that maps each GameType to another HashMap, which maps lobby IDs
     * to Lobby instances.
     */
    private HashMap<GameType, HashMap<String, Lobby>> lobbiesByGameType;

    private HashSet<String> usedJoinCodes;

    private LobbyDatabase() {
        lobbiesByGameType = new HashMap<>();
        usedJoinCodes = new HashSet<>();
    }

    public void reset() {
        lobbiesByGameType.clear();
        usedJoinCodes.clear();
    }

    public static LobbyDatabase getInstance() {
        if (instance == null) {
            instance = new LobbyDatabase();
        }
        return instance;
    }

    public Lobby newLobby(String ID, GameType game, int capacity){
        String joinCode = this.generateJoinCode();
        Lobby lobby = new Lobby(ID, game, capacity, joinCode);
        this.createLobby(lobby);
        this.addJoinCode(joinCode);
        return lobby;
    }

    public void createLobby(Lobby lobby) {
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
            for (int i = 0; i < Config.joinCodeLength; i++) {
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
