package ca.ucalgary.seng300.platformcore;

public class LeaderboardExport {
    private String playerId;
    private PlayerStats playerStats;

    public LeaderboardExport(String playerId, PlayerStats playerStats) {
        this.playerId = playerId;
        this.playerStats = playerStats;
    }

    public String getPlayerId() {
        return playerId;
    }
    public PlayerStats getPlayerStats() {
        return playerStats;
    }
}
