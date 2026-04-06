package ca.ucalgary.seng300.network;

import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.database.Database;
import ca.ucalgary.seng300.database.LeaderboardDatabase;
import ca.ucalgary.seng300.database.SessionStore;
import ca.ucalgary.seng300.platformcore.GameStats;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.Leaderboard;
import ca.ucalgary.seng300.platformcore.PlayerStats;
import ca.ucalgary.seng300.validation.account.AccountDatabaseManager;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.account.stubs.CredentialsStoreStub;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;
import ca.ucalgary.seng300.validation.account.stubs.TokenManager;
import ca.ucalgary.seng300.validation.account.stubs.UserCredentials;

public class Inspect {
    private static AccountDatabase accountDb = Database.getInstance(AccountDatabase.class);
    private static SessionStore sessionStore = Database.getInstance(SessionStore.class);
    private static LeaderboardDatabase leaderboardDatabase = Database.getInstance(LeaderboardDatabase.class);

    public static void printSession(SessionToken token) {
        System.out.println("Session Token:");
        System.out.println("  User ID: " + token.userID);
        System.out.println("  Token Value: " + token.tokenValue);
        System.out.println("  Created At: " + token.createdAt);
    }

    public static void inspectActiveSessions() {
        AccountDatabaseManager manager = accountDb.getData();
        TokenManager tokenManager = manager.getTokenManager();
        for (UserID userId : tokenManager.getTokenStore().keySet()) {
            System.out.println("Active session for user: " + userId);
            printSession(tokenManager.getToken(userId));
        }
    }

    public static void inspectCurrentSession() {
        SessionToken currentSession = sessionStore.getData();
        if (currentSession != null && !currentSession.tokenValue.isEmpty()) {
            System.out.println("Current active session:");
            printSession(currentSession);
        } else {
            System.out.println("No active session found.");
        }
    }

    public static void inspectAccounts() {
        AccountDatabaseManager manager = accountDb.getData();
        System.out.println("Registered accounts:");
        CredentialsStoreStub credsStore = manager.getCredentialsStore();
        
        for (String username: credsStore.getCredentialsStore().keySet()) {
            UserCredentials creds = credsStore.getCredentials(username);
            System.out.println("    User ID: " + creds.profile.userID);
            System.out.println("    Username: " + creds.profile.username);
            System.out.println("    Hashed Password: " + creds.hashedPassword);
        }
    }

    public static void writeStats(String username, PlayerStats newStats){
        AccountDatabaseManager manager = accountDb.getData();
        CredentialsStoreStub credsStore = manager.getCredentialsStore();
        UserCredentials creds = credsStore.getCredentials(username);
        if (creds == null) {
            System.out.println("User not found: " + username);
            return;
        }
        Leaderboard ldb = leaderboardDatabase.getData();
        ldb.updateGameStats(creds.profile.userID, newStats);
        leaderboardDatabase.save();
    }

    public static void inspectLeaderboard() {
        Leaderboard ldb = leaderboardDatabase.getData();
        for (UserID userId : ldb.getPlayerStatsMap().keySet()) {
            System.out.println("Stats for user: " + userId);
            PlayerStats stats = ldb.getPlayerStats(userId);
            for (GameType gameType : GameType.values()) {
                GameStats gameStats = stats.getStatsForGame(gameType);
                System.out.println("  " + gameType + ": ELO=" + gameStats.getEloRating() +
                                   ", Wins=" + gameStats.getWins() +
                                   ", Losses=" + gameStats.getLosses() +
                                   ", Draws=" + gameStats.getDraws());
            }
        }
    }

    public static void main(String[] args) {
        accountDb.connect();
        sessionStore.connect();
        leaderboardDatabase.connect();

        // inspectActiveSessions();
        // inspectCurrentSession();
        // inspectAccounts();
        PlayerStats newStats = new PlayerStats();
        newStats.setGameStats(GameType.TICTACTOE, new GameStats(1200, 5, 3, 7));
        newStats.setGameStats(GameType.CONNECTFOUR, new GameStats(1500, 8, 2, 9));
        writeStats("thomas", newStats);

        inspectLeaderboard();
    }
}
