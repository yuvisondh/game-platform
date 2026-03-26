package ca.ucalgary.seng300.platformcore;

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

    /**
     * Retrieves the top N players from the leaderboard based on their ELO ratings.
     * @param topN The number of top players to retrieve.
     * @return An ArrayList of PlayerStats representing the top players.
     */
    public ArrayList<PlayerStats> getTopPlayers(int topN) {
        ArrayList<PlayerStats> topPlayers = new ArrayList<>(this.getPlayerStatsMap().values());
        topPlayers.sort((a, b) -> Integer.compare(b.getEloRating(), a.getEloRating()));
        return new ArrayList<>(topPlayers.subList(0, Math.min(topN, topPlayers.size())));
    }
}
