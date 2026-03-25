package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import ca.ucalgary.seng300.platformcore.MatchResult;

// Serializable just temporarily for account database
// Tends to change
public class Player implements Serializable {
    private PlayerState state;
    private String ID;


    private static final int DEFAULT_ELO = 1000;
    private final Map<GameType, GameStats> statsPerGame;

    private void init() {
        for (GameType type : GameType.values())
        {
            statsPerGame.put(type, new GameStats(DEFAULT_ELO));
        }
    }

    public Player() {
        // Temporary before merging with validation
        this.ID = UUID.randomUUID().toString();
        this.statsPerGame = new EnumMap<>(GameType.class);
        init();
    }

    public Player (String id)
    {
        this.ID = id;
        this.statsPerGame = new EnumMap<>(GameType.class);
        init();
    }

    public String getID() {
		return ID;
	}

	public void setID(String iD) {
		ID = iD;
	}

	public Player(Map<GameType, GameStats> statsPerGame) {
        this.statsPerGame = statsPerGame;
        this.state = PlayerState.DASHBOARD;
    }

    public PlayerState getState() {
        return state;
    }

    public boolean isReadyForMatch() {
        return state == PlayerState.READY_FOR_MATCH;
    }

    public void playGame(){
        this.state = PlayerState.IN_GAME;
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


    // returns stats for a specific game type.
    public GameStats getGameStats(GameType gameType)
    {
        return statsPerGame.get(gameType);
    }

    // recods the outcome of a completed match for the given game type. ELO recalc should be done externally by an EloCalc before calling this!!!
    public void recordResult(GameType gameType, MatchResult result, int newElo)
    {
        GameStats stats = statsPerGame.get(gameType);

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
