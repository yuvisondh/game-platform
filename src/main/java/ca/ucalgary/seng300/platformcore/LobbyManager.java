package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;
import java.util.HashMap;
import java.util.HashSet;

public class LobbyManager implements Serializable {
    private static LobbyManager instance = null;

    /**
     * A HashMap that maps each GameType to another HashMap, which maps lobby IDs
     * to Lobby instances.
     */
    private HashMap<GameType, HashMap<String, Lobby>> lobbiesByGameType;

    private HashSet<String> usedJoinCodes;

    private LobbyManager() {}

    public static LobbyManager getInstance() {
        if (instance == null) {
            instance = new LobbyManager();
        }
        return instance;
    }

    public void createLobby(Lobby lobby) {
        lobbiesByGameType.put(lobby.getGameType(), new HashMap<>());
        lobbiesByGameType.get(lobby.getGameType()).put(lobby.getID(), lobby);
    }

    public void removeLobby(Lobby lobby) {
        if (lobbiesByGameType.containsKey(lobby.getGameType())) {
            lobbiesByGameType.get(lobby.getGameType()).remove(lobby.getID());
        }
        throw new IllegalArgumentException("Lobby not found: " + lobby.getID() + " for game type: " + lobby.getGameType());
    }

    public void addJoinCode(String joinCode) {
        usedJoinCodes.add(joinCode);
    }

    public Boolean validJoinCode(String joinCode) {
        return !usedJoinCodes.contains(joinCode);
    }

    public Boolean removeJoinCode(String joinCode) {
        return usedJoinCodes.remove(joinCode);
    }
}
