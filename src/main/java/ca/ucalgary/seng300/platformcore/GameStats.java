package ca.ucalgary.seng300.platformcore;

// holds a player's stats for a specific game type
// tracks ELO rating, wins, losses, and total games player

// this is stub too!

public class GameStats
{
    private int eloRating;
    private int wins;
    private int losses;
    private int draws;

    public GameStats(int initialElo)
    {
        this.eloRating = initialElo;
    }

    public int getEloRating()
    {
        return eloRating;
    }

    public int getWins()
    {
        return wins;
    }

    public int getLosses()
    {
        return losses;
    }

    public int getDraws()
    {
        return draws;
    }

    public int getTotalGames()
    {
        return wins + losses + draws;
    }

    public void recordWin()
    {
        wins++;
    }

    public void recordLoss()
    {
        losses++;
    }

    public void recordDraws()
    {
        draws++;
    }

    // the ELO Calc should be performed externally and then update this rating directly.
    public void setEloRating(int newRating)
    {
        this.eloRating = newRating;
    }
}
