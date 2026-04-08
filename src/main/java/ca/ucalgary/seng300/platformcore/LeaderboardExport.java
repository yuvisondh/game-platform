package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;

import ca.ucalgary.seng300.validation.account.records.UserID;

public class LeaderboardExport implements Serializable {
    private static final long serialVersionUID = 1L;
    private UserID playerId;
    private PlayerStats playerStats;

    public LeaderboardExport(UserID playerId, PlayerStats playerStats) {
        this.playerId = playerId;
        this.playerStats = playerStats;
    }

    public UserID getPlayerId() {
        return playerId;
    }
    public PlayerStats getPlayerStats() {
        return playerStats;
    }
}
