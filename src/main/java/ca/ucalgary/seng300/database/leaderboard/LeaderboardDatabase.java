package ca.ucalgary.seng300.database.leaderboard;

import java.util.ArrayList;

import ca.ucalgary.seng300.database.Database;
import ca.ucalgary.seng300.database.leaderboard.Leaderboard;
import ca.ucalgary.seng300.Config;

public class LeaderboardDatabase extends Database {
    private Leaderboard leaderboard;
    
    public LeaderboardDatabase() {
        this.databaseName = Config.LEADERBOARD_FILE;
        this.leaderboard = new Leaderboard();
    }

    public void loadLeaderboard() {
    }

    public void updateLeaderboard(ArrayList<PlayerStats> playerStatsList) {
        this.leaderboard.updatePlayerStats(playerStatsList);
    }
}
