package ca.ucalgary.seng300.database;

import ca.ucalgary.seng300.platformcore.LobbyManager;
import ca.ucalgary.seng300.Config;

public class LobbyDatabase extends Database {
    private LobbyManager lobbyManager;

    @Override
    protected void setDatabaseName() {
        this.databaseName = Config.LOBBY_FILE;
    }
}
