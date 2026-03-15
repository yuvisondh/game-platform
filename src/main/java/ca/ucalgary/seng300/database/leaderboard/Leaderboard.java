package ca.ucalgary.seng300.database.leaderboard;

import ca.ucalgary.seng300.database.leaderboard.PlayerStats;

import java.util.ArrayList;
import java.util.HashMap;
import java.io.Serializable;

/**
 * Class representing the leaderboard, which maintains player statistics and rankings.
 */
public class Leaderboard implements Serializable {
    private HashMap<String, PlayerStats> playerStatsMap;

    public Leaderboard() {
        this.playerStatsMap = new HashMap<>();
    }

    /**
     * Updates the player statistics in the leaderboard with a list of PlayerStats.
     * @param playerStatsList An ArrayList of PlayerStats to update the leaderboard with.
     */
    public void updatePlayerStats(ArrayList<PlayerStats> playerStatsList) {
        for(PlayerStats stats : playerStatsList) {
            playerStatsMap.put(stats.getPlayerID(), stats);
        }
    }

    public HashMap<String, PlayerStats> getPlayerStatsMap() {
        return playerStatsMap;
    }

}
