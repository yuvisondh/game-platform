package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;

import ca.ucalgary.seng300.Config;

/**
 * Class representing the statistics of a player, including wins, total games played, and ELO rating.
 */
public class PlayerStats implements Serializable {
    private String playerID;
    private int wins;
    private int totalGames;
    private int eloRating;

	public PlayerStats(String playerName) {
        this.playerID = playerName;
        this.wins = 0;
        this.totalGames = 0;
        this.eloRating = Config.DEFAULT_ELO;
    }

    public PlayerStats(String playerName, int eloRating, int wins, int totalGames) {
		this.playerID = playerName;
		this.eloRating = eloRating;
		this.wins = wins;
		this.totalGames = totalGames;
	}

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

    public String getPlayerID() {
        return playerID;
    }

    public int getWins() {
        return wins;
    }
}
