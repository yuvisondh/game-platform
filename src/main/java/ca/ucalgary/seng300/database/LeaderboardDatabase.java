package ca.ucalgary.seng300.database;

import java.util.ArrayList;

import ca.ucalgary.seng300.platformcore.Leaderboard;
import ca.ucalgary.seng300.platformcore.PlayerStats;
import ca.ucalgary.seng300.Config;

/*
 * LeaderboardDatabase is responsible for managing the leaderboard data
 * It extends the Database class to utilize common database functionalities.
 */
public class LeaderboardDatabase extends Database<Leaderboard> {
    private LeaderboardDatabase() {
        super(Leaderboard.class, Config.LEADERBOARD_FILE);
    }

	@Override
	protected Leaderboard getDefaultData() {
	    return new Leaderboard();
	}

    /**
     * Updates the leaderboard with a list of player statistics and database
     * @param playerStatsList An ArrayList of PlayerStats to update the leaderboard with.
     */
    public void updateLeaderboard(ArrayList<PlayerStats> playerStatsList) {
        Leaderboard leaderboard = this.getData();
        leaderboard.updatePlayerStats(playerStatsList);
        this.saveDatabase();
    }

    /**
     * Retrieves the top N players from the leaderboard based on their ELO ratings.
     * @param topN The number of top players to retrieve.
     * @return An ArrayList of PlayerStats representing the top players.
     */
    public ArrayList<PlayerStats> getTopPlayers(int topN) {
        Leaderboard leaderboard = this.getData();
        ArrayList<PlayerStats> topPlayers = new ArrayList<>(leaderboard.getPlayerStatsMap().values());
        topPlayers.sort((a, b) -> Integer.compare(b.getEloRating(), a.getEloRating()));
        return new ArrayList<>(topPlayers.subList(0, Math.min(topN, topPlayers.size())));
    }
}
