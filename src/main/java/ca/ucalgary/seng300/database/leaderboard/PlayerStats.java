package ca.ucalgary.seng300.database.leaderboard;

import ca.ucalgary.seng300.Config;

public class PlayerStats {
    private String playerID;
    private int wins;
    private int totalGames;
    private int eloRating;

    public void setPlayerID(String playerName) {
		this.playerID = playerName;
	}

	public void setWins(int wins) {
		this.wins = wins;
	}

	public int getTotalGames() {
		return totalGames;
	}

	public void setTotalGames(int totalGames) {
		this.totalGames = totalGames;
	}

	public int getEloRating() {
		return eloRating;
	}

	public void setEloRating(int eloRating) {
		this.eloRating = eloRating;
	}

	public PlayerStats(String playerName) {
        this.playerID = playerName;
        this.wins = 0;
        this.totalGames = 0;
        this.eloRating = Config.DEFAULT_ELO;
    }

    public String getPlayerID() {
        return playerID;
    }

    public int getWins() {
        return wins;
    }
}
