package ca.ucalgary.seng300.database.leaderboard;

import ca.ucalgary.seng300.database.DataEntry;
import ca.ucalgary.seng300.database.leaderboard.PlayerStats;

import java.util.ArrayList;
import java.util.HashMap;

public class Leaderboard extends DataEntry<Leaderboard> {
    private HashMap<String, PlayerStats> playerStatsMap;

    public Leaderboard() {
        this.playerStatsMap = new HashMap<>();
    }

    public void updatePlayerStats(ArrayList<PlayerStats> playerStatsList) {
        for(PlayerStats stats : playerStatsList) {
            playerStatsMap.put(stats.getPlayerID(), stats);
        }
    }

	@Override
	public String toJson() {
	    // TODO: Implement JSON serialization logic for the leaderboard
	}

	@Override
	public Leaderboard fromJson(String json) {
	    // TODO: Implement JSON deserialization logic for the leaderboard
	}
}
