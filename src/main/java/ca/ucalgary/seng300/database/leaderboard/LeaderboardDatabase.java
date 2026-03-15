package ca.ucalgary.seng300.database.leaderboard;

import java.util.ArrayList;

import ca.ucalgary.seng300.database.Database;
import ca.ucalgary.seng300.Config;

/*
 * LeaderboardDatabase is responsible for managing the leaderboard data
 * It extends the Database class to utilize common database functionalities.
 */
public class LeaderboardDatabase extends Database {
    private Leaderboard leaderboard;
    
    public LeaderboardDatabase() {
        this.leaderboard = new Leaderboard();
    }

    /**
     * Connects to the database and loads the leaderboard data.
     */
    @Override
    public void connect() {
        super.connect();
        this.loadLeaderboard();
    }

    /**
     * Loads the leaderboard data from the database and populates the leaderboard object.
     */
    public void loadLeaderboard() {
        String jsonData = this.readDatabase();
        // this.leaderboard = this.leaderboard.fromJson(jsonData);
    }

    /**
     * Updates the leaderboard with a list of player statistics.
     * @param playerStatsList An ArrayList of PlayerStats to update the leaderboard with.
     */
    public void updateLeaderboard(ArrayList<PlayerStats> playerStatsList) {
        this.leaderboard.updatePlayerStats(playerStatsList);
    }

    /**
     * Retrieves the top N players from the leaderboard based on their ELO ratings.
     * @param topN The number of top players to retrieve.
     * @return An ArrayList of PlayerStats representing the top players.
     */
    public ArrayList<PlayerStats> getTopPlayers(int topN) {
        ArrayList<PlayerStats> topPlayers = new ArrayList<>(leaderboard.getPlayerStatsMap().values());
        topPlayers.sort((a, b) -> Integer.compare(b.getEloRating(), a.getEloRating()));
        return new ArrayList<>(topPlayers.subList(0, Math.min(topN, topPlayers.size())));
    }

	@Override
	protected void setDatabaseName() {
	    this.databaseName = Config.LEADERBOARD_FILE;
	}
}
