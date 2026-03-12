package ca.ucalgary.seng300.platformcore;

// represents a player on the platform
// holds id and per-game stats

import java.util.EnumMap;
import java.util.Map;
import ca.ucalgary.seng300.platformcore.MatchResult;

// this is a stub. Authentication is handled by the database team.
public class Player
{

    private static final int DEFAULT_ELO = 1000;

    private final String id;
    private final Map<GameType, GameStats> statsPerGame;

    public Player (String id)
    {
        this.id = id;
        this.statsPerGame = new EnumMap<>(GameType.class);

        for (GameType type : GameType.values())
        {
            statsPerGame.put(type, new GameStats(DEFAULT_ELO));
        }
    }

    // returns playerId
    public String getId()
    {
        return id;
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

        return id.equals(other.id);
    }

    public int hashCode()
    {
        return id.hashCode();
    }

    public String toString()
    {
        return "Player{id=" + id + "}";
    }
}
