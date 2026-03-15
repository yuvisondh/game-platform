package ca.ucalgary.seng300.database;

import ca.ucalgary.seng300.Config;
import ca.ucalgary.seng300.platformcore.Lobby;
import ca.ucalgary.seng300.platformcore.LobbyManager;

public class LobbyDatabase extends Database<LobbyManager> {
    private LobbyDatabase() { super(LobbyManager.class, Config.LOBBY_FILE); }

    public void addLobby(Lobby lobby) {
        LobbyManager lobbyManager = this.getData();
        lobbyManager.createLobby(null);
        this.saveDatabase();
    }

    public void removeLobby(Lobby lobby) {
        LobbyManager lobbyManager = this.getData();
        lobbyManager.removeLobby(null);
        this.saveDatabase();
    }

    public void deleteLobby(Lobby lobby) {
        LobbyManager lobbyManager = this.getData();
        this.removeLobby(lobby);
        lobbyManager.removeJoinCode(lobby.getJoinCode());
    }

    @Override
    protected LobbyManager getDefaultData() {
        return LobbyManager.getInstance();
    }
}
