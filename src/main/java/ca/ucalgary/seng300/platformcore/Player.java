package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;

import ca.ucalgary.seng300.validation.account.records.UserID;

// Serializable just temporarily for account database
// Tends to change
public class Player implements Serializable {
    private PlayerState state;
    private UserID ID;
    private PlayerStats stats;
    private LobbyID lobbyId;
    private String username;

    public Player (UserID id, String username)
    {
        this.ID = id;
        this.username = username;
        this.stats = new PlayerStats();
        this.state = PlayerState.DASHBOARD;
    }

    public UserID getID() {
		return ID;
	}

	public String getUsername() {
        return username;
    }

	public void setID(UserID iD) {
		ID = iD;
	}

	public LobbyID getLobbyId() {
        return lobbyId;
    }

	public Player(PlayerStats statsPerGame) {
	    this.stats = statsPerGame;
    }

    public PlayerState getState() {
        return state;
    }

    public boolean isReadyForMatch() {
        return state == PlayerState.READY_FOR_MATCH;
    }

    public void playGame(){
        // Dont know if UI has the ready yet?
        // if (state != PlayerState.READY_FOR_MATCH) {
        //     throw new IllegalStateException("Player must be ready for match to play game");
        // }
        this.state = PlayerState.IN_GAME;
    }

    public void joinLobby(LobbyID lobbyId) {
        assert state == PlayerState.DASHBOARD : "Player must be on dashboard to join lobby";
        this.lobbyId = lobbyId;
        this.state = PlayerState.IN_LOBBY;
    }

    public void leaveLobby() {
        assert state == PlayerState.IN_LOBBY : "Player must be in lobby to leave lobby";
        this.lobbyId = null;
        this.state = PlayerState.DASHBOARD;
    }

    public void readyForMatch() {
        assert state == PlayerState.IN_LOBBY : "Player must be in lobby to be ready for match";
        state = PlayerState.READY_FOR_MATCH;
    }

    public void redirectToDashboard() {
        this.state = PlayerState.DASHBOARD;
        // TODO: Redirect player to dashboard
    }

    public void setState(PlayerState state) {
        assert state != PlayerState.READY_FOR_MATCH : "Use method readyForMatch() to set state to READY_FOR_MATCH";
        this.state = state;
    }

    public PlayerStats getStats() {
        return stats;
    }


    // returns stats for a specific game type.
    public GameStats getGameStats(GameType gameType)
    {
        return stats.getStatsForGame(gameType);
    }

    public void setGameStats(GameType gameType, GameStats stats)
    {
        this.stats.updateStatsForGame(gameType, stats);
    }

    public void setStats(PlayerStats stats) {
        this.stats = stats;
    }

    // recods the outcome of a completed match for the given game type. ELO recalc should be done externally by an EloCalc before calling this!!!
    public void recordResult(GameType gameType, MatchResult result, int newElo)
    {
        GameStats stats = getGameStats(gameType);

        switch (result)
        {
            case WIN -> stats.recordWin();
            case LOSS -> stats.recordLoss();
            case DRAW -> stats.recordDraws();
        }
        stats.setEloRating(newElo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
        {
            return true;
        }
        if (!(obj instanceof Player other)) {
            return false;
        }

        return ID.equals(other.ID);
    }

    public int hashCode()
    {
        return ID.hashCode();
    }

    public String toString()
    {
        return "Player{id=" + ID + "}";
    }
// represents a player on the platform
// holds id and per-game stats



}
