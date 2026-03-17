package ca.ucalgary.seng300.database.leaderboard;

import ca.ucalgary.seng300.database.DataEntry;
import ca.ucalgary.seng300.database.leaderboard.PlayerStats;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Class representing the leaderboard, which maintains player statistics and rankings.
 */
public class Leaderboard extends DataEntry<Leaderboard> {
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


    /**
     * Serializes the leaderboard data to a JSON string.
     * @return A JSON string representing the leaderboard data.
     */
	@Override
	public String toJson() {
	    // TODO: Implement JSON serialization logic for the leaderboard
    return "";
	}

    /**
     * Deserializes a JSON string to create a Leaderboard object.
     * @param json The JSON string representing the leaderboard data.
     * @return A Leaderboard object populated with the data from the JSON string.
     */
	@Override
	public Leaderboard fromJson(String json) {
	    if (json == null || json.isEmpty()) {
            return new Leaderboard();
        } 
        // TODO: Implement JSON deserialization logic for the leaderboard
        return new Leaderboard();
	}
}
