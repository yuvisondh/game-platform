package ca.ucalgary.seng300.database;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.io.File;

import ca.ucalgary.seng300.Config;
import ca.ucalgary.seng300.platformcore.Leaderboard;
import ca.ucalgary.seng300.platformcore.PlayerStats;

public class LeaderboardDatabaseTest {
    private static LeaderboardDatabase leaderboardDatabase;

    @BeforeAll
    public static void setUp() {
        leaderboardDatabase = Database.getInstance(LeaderboardDatabase.class);
        leaderboardDatabase.connect();
    }
    @AfterAll
    public static void tearDown() {
        File folder = new File(Config.DATABASE_FOLDER);
        if (folder.exists() && folder.isDirectory()) {
            for (File file : folder.listFiles()) {
                file.delete();
            }
        }
        folder.delete();
    }

    public static ArrayList<PlayerStats> createSamplePlayerStats() {
        ArrayList<PlayerStats> playerStatsList = new ArrayList<>();
        playerStatsList.add(new PlayerStats("player1", 1500, 10, 5));
        playerStatsList.add(new PlayerStats("player2", 1600, 20, 10));
        playerStatsList.add(new PlayerStats("player3", 1400, 5, 15));
        return playerStatsList;
    }

    @Test
    void testUpdateLeaderboard() {
        ArrayList<PlayerStats> playerStatsList = createSamplePlayerStats();
        Leaderboard leaderboard = leaderboardDatabase.getData();
        leaderboard.updatePlayerStats(playerStatsList);
        leaderboardDatabase.save();
        
        Leaderboard updatedLeaderboard = leaderboardDatabase.getData();
        assertEquals(3, updatedLeaderboard.getPlayerStatsMap().size());
        assertEquals(1500, updatedLeaderboard.getPlayerStatsMap().get("player1").getEloRating());
        assertEquals(1600, updatedLeaderboard.getPlayerStatsMap().get("player2").getEloRating());
        assertEquals(1400, updatedLeaderboard.getPlayerStatsMap().get("player3").getEloRating());
    }

    @Test
    void testTopKPlayers() {
        ArrayList<PlayerStats> playerStatsList = createSamplePlayerStats();
        Leaderboard leaderboard = leaderboardDatabase.getData();
        leaderboard.updatePlayerStats(playerStatsList);

        ArrayList<PlayerStats> top2Players = leaderboard.getTopPlayers(2);

        assertEquals(2, top2Players.size());
        assertEquals("player2", top2Players.get(0).getPlayerID());
        assertEquals("player1", top2Players.get(1).getPlayerID());
    }

}

