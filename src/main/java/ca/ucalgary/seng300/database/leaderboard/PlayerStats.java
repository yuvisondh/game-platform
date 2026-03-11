package ca.ucalgary.seng300.database.leaderboard;

public class PlayerStats {
    private String playerName;
    private int wins;
    private int losses;
    private int totalGames;
    private int eloRating;

    public void setPlayerName(String playerName) {
		this.playerName = playerName;
	}

	public void setWins(int wins) {
		this.wins = wins;
	}

	public void setLosses(int losses) {
		this.losses = losses;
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
        this.playerName = playerName;
        this.wins = 0;
        this.losses = 0;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }
}
