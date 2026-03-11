package ca.ucalgary.seng300.database.leaderboard;

import ca.ucalgary.seng300.platformcore.Player;

public class Leaderboard {
    private LeaderboardDatabase database;

    public Leaderboard() {
        this.database = new LeaderboardDatabase();
    }

    public void updatePlayerStats(Player player) {
    }

    public PlayerStats getPlayerStats(Player player) {
        return null;
    }
}
