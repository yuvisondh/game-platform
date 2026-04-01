package ca.ucalgary.seng300.network;

import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.database.Database;
import ca.ucalgary.seng300.database.SessionStore;
import ca.ucalgary.seng300.validation.account.AccountDatabaseManager;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;
import ca.ucalgary.seng300.validation.account.stubs.TokenManager;

public class Inspect {
    private static AccountDatabase accountDb = Database.getInstance(AccountDatabase.class);
    private static SessionStore sessionStore = Database.getInstance(SessionStore.class);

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

    public static void main(String[] args) {
        accountDb.connect();
        sessionStore.connect();

        inspectActiveSessions();
        inspectCurrentSession();
    }
}
