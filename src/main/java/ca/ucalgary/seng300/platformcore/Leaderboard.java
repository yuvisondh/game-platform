package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Class representing the leaderboard, which maintains player statistics and
 * rankings.
 */
public class Leaderboard implements Serializable {
    // Map of player IDs to their corresponding GameStats
    private HashMap<String, PlayerStats> playerStatsMap;

    public Leaderboard() { this.playerStatsMap = new HashMap<>(); }

    public void updateGameStats(String playerId, PlayerStats playerStatsList) {
        playerStatsMap.put(playerId, playerStatsList);
    }

    public HashMap<String, PlayerStats> getPlayerStatsMap() { return playerStatsMap; }

    /**
     * Retrieves the top N players from the leaderboard based on their ELO
     * ratings.
     *
     * @param topN The number of top players to retrieve.
     * @return An ArrayList of GameStats representing the top players.
     */
    public ArrayList<LeaderboardExport> getTopPlayers(int topN, GameType gameType) {
        final ArrayList<LeaderboardExport> topPlayers = new ArrayList<>();
        for (String playerId : playerStatsMap.keySet()) {
            PlayerStats stats = playerStatsMap.get(playerId);
            topPlayers.add(new LeaderboardExport(playerId, stats));
        }
        topPlayers.sort((a, b) -> Integer.compare(
            b.getPlayerStats().getStatsForGame(gameType).getEloRating(),
            a.getPlayerStats().getStatsForGame(gameType).getEloRating())
        );
        return new ArrayList<>(topPlayers.subList(0, Math.min(topN, topPlayers.size())));
    }
}
