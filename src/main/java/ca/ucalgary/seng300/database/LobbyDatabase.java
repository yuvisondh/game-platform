package ca.ucalgary.seng300.database;

import ca.ucalgary.seng300.platformcore.LobbyManager;
import ca.ucalgary.seng300.platformcore.Lobby;
import ca.ucalgary.seng300.Config;

public class LobbyDatabase extends Database<LobbyManager> {
    private LobbyDatabase() {
        super(LobbyManager.class, Config.LOBBY_FILE);
    }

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

    @Override
    protected LobbyManager getDefaultData() {
        return LobbyManager.getInstance();
    }
}
