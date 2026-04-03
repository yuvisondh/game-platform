package ca.ucalgary.seng300;

import ca.ucalgary.seng300.database.SessionStore;
import ca.ucalgary.seng300.leaderboard.LeaderboardEntry;
import ca.ucalgary.seng300.leaderboard.LeaderboardStubData;
import ca.ucalgary.seng300.leaderboard.SeasonProgress;
import ca.ucalgary.seng300.leaderboard.UserStats;
import ca.ucalgary.seng300.network.Client;
import ca.ucalgary.seng300.network.handler.client.AuthHandler;
import ca.ucalgary.seng300.network.handler.client.LobbyHandler;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

import java.util.List;

import java.util.List;
import java.util.function.Consumer;

public class Bridge {
    private final WebEngine engine;

    private AuthHandler authHandler;
    private LobbyHandler lobbyHandler;
    private SessionStore sessionDb;

    public Bridge(WebEngine engine, Client client, SessionStore sessionDb) {
        this.engine = engine;
        this.authHandler = client.router.getHandler(AuthHandler.class);
        this.lobbyHandler = client.router.getHandler(LobbyHandler.class);
        this.sessionDb = sessionDb;
        setUpHandlers();
    }

    public void setUpHandlers() {
        setUpAuth();
        setUpLobby();
    }

    public void setUpLobby(){
        lobbyHandler.setOnCreate(res -> {
            Platform.runLater(() -> {
                engine.executeScript("onLobbyCreate(" + res.lobbyId() + "," + res.joinCode() + ")");
            });
        });

        lobbyHandler.setOnJoin(res -> {
            Platform.runLater(() -> {
                engine.executeScript("onLobbyJoin()");
            });
        });

        lobbyHandler.setOnError(err -> {
            Platform.runLater(() -> {
                String msg = escapeJs(err.message());
                engine.executeScript("onLobbyError('" + msg + "')");
            });
        });
    }

    public void setUpAuth() {
        authHandler.setOnSignup(res -> {
            Platform.runLater(() -> {
                engine.executeScript("onSignup()");
            });
        });

        authHandler.setOnLogin(res -> {
            Platform.runLater(() -> {
                // Call back into JS with the result
                engine.executeScript("onLogin()");
                SessionToken token = sessionDb.getData();
                SessionToken returnToken = res.token();
                token.setToken(returnToken);
                sessionDb.save();
            });
        });

        authHandler.setOnError(err -> {
            Platform.runLater(() -> {
                String msg = escapeJs(err.message());
                engine.executeScript("onAuthFail('" + msg + "')");
            });
        });
    }

    public void createLobby(String gameType, String visibility) {
        lobbyHandler.createLobby(GameType.valueOf(gameType));
    }

 // expose bridge to JS
    public void attachBridge() {
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("bridge", this);
            }
        });
    }

    // Called from JavaScript
    public void navigateTo(String page) {
        var resource = getClass().getResource("/ca/ucalgary/seng300/views/" + page);

        if (resource == null) {
            System.out.println("Could not find page: " + page);
            return;
        }

        String url = resource.toExternalForm();
        Platform.runLater(() -> engine.load(url));
    }

    // Called from login/signup JavaScript
    public void createAccount(String username, String password) {
        authHandler.createAccount(username, password);
    }

    public void login(String username, String password) {
        authHandler.login(username, password);
    }

    public void setUsername(String username){
        engine.executeScript("updateDashboardUI('" + username + "')");
    }

    // Called from JavaScript
    public void log(String message) {
        System.out.println("[JS]: " + message);
    }

    public void handleNavigation(String action) {
        Platform.runLater(() -> {
            switch (action) {
                case "PROFILE":
                    navigateTo("view-profile.html");
                    break;
                case "LOBBY":
                    navigateTo("lobbyCreateMatch.html");
                    break;
                case "LEADERBOARD":
                    navigateTo("leaderboard.html");
                    break;
                case "LOGOUT":
                    navigateTo("login-signup.html");
                    break;
                case "WAITINGROOM":
                    navigateTo("waitingRoom.html");
                    break;
                case "CANCEL":
                    navigateTo("lobbyCreateMatch.html");
                    break;
                case "RETURNPRIVATE":
                    navigateTo("lobbyPrivate.html");
                    break;
                case "TICTACTOE":
                    navigateTo("tictactoe.html");
                    break;
                case "CONNECT4":
                    navigateTo("connect4.html");
                    break;
                default:
                    navigateTo("dashboard.html");
                    engine.executeScript("window.alert('The page you want to go to doesnt exist')");
                    System.out.println("Unknown action: " + action);
            }
        });
    }

    public void sendUsernames(String u1, String u2) {
        engine.executeScript("startGame('" + u1 + "', '" + u2 + "')");
    }

    public void validateMove(String gameType, String gameState,
                             int row, int column,
                             String playerIds, String currentTurnId) {
        engine.executeScript("applyMove(" + (row * 3 + column) + ")");
    }

    public void receiveMove(String gameType, String gameState,
                            int row, int column,
                            String playerIds, String currentTurnId) {
        // TODO: Send move to platform core
    }

    public void validateWinState(String gameType, String gameState) {
        // TODO: hook real win validation here
    }

    // ---------------- Leaderboard ----------------

    public void sendLeaderboardData() {
        List<LeaderboardEntry> entries = LeaderboardStubData.getLeaderboardEntries();
        engine.executeScript("renderLeaderboard(" + convertEntriesToJsArray(entries) + ");");
    }

    public void sendUserStats() {
        UserStats stats = LeaderboardStubData.getUserStats();
        engine.executeScript("setUserStats(" + convertUserStatsToJsObject(stats) + ");");
    }

    public void sendSeasonProgress() {
        SeasonProgress progress = LeaderboardStubData.getSeasonProgress();
        engine.executeScript("setSeasonProgress(" + convertSeasonProgressToJsObject(progress) + ");");
    }
    /**
     * This is the real non-mockup methods
    public void sendLeaderboardData() {
        List<LeaderboardEntry> entries = getLeaderboardEntries();
        engine.executeScript("renderLeaderboard(" + convertEntriesToJsArray(entries) + ");");
    }

    public void sendUserStats() {
        UserStats stats = getUserStats();
        engine.executeScript("setUserStats(" + convertUserStatsToJsObject(stats) + ");");
    }

    public void sendSeasonProgress() {
        SeasonProgress progress = getSeasonProgress();
        engine.executeScript("setSeasonProgress(" + convertSeasonProgressToJsObject(progress) + ");");
    }
    **/

    // Platform core integration stubs
    private List<LeaderboardEntry> getLeaderboardEntries() {
        throw new UnsupportedOperationException("TODO: implement leaderboard entries retrieval from platform core");
    }

    private UserStats getUserStats() {
        throw new UnsupportedOperationException("TODO: implement user stats retrieval from platform core");
    }

    private SeasonProgress getSeasonProgress() {
        throw new UnsupportedOperationException("TODO: implement season progress retrieval from platform core");
    }

    private String convertEntriesToJsArray(List<LeaderboardEntry> entries) {
        StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry entry = entries.get(i);

            sb.append("{")
                    .append("rank:").append(entry.getRank()).append(",")
                    .append("player:\"").append(escapeJs(entry.getPlayer())).append("\",")
                    .append("elo:").append(entry.getElo()).append(",")
                    .append("wins:").append(entry.getWins()).append(",")
                    .append("losses:").append(entry.getLosses()).append(",")
                    .append("winRate:\"").append(escapeJs(entry.getWinRate())).append("\"")
                    .append("}");

            if (i < entries.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");
        return sb.toString();
    }

    private String convertUserStatsToJsObject(UserStats stats) {
        return "{"
                + "currentRank:\"" + escapeJs(stats.getCurrentRank()) + "\","
                + "eloRating:" + stats.getEloRating() + ","
                + "wins:" + stats.getWins() + ","
                + "losses:" + stats.getLosses() + ","
                + "winRate:\"" + escapeJs(stats.getWinRate()) + "\","
                + "totalGamesPlayed:" + stats.getTotalGamesPlayed()
                + "}";
    }

    private String convertSeasonProgressToJsObject(SeasonProgress progress) {
        return "{"
                + "nextRank:\"" + escapeJs(progress.getNextRank()) + "\","
                + "eloNeeded:" + progress.getEloNeeded() + ","
                + "seasonEndsIn:\"" + escapeJs(progress.getSeasonEndsIn()) + "\""
                + "}";
    }

    private String escapeJs(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }


    public void renderLoginUI() {
        navigateTo("login-signup.html");
    }

    public void renderManageProfileUI() {
        navigateTo("ManageProfile.html");
    }

    public void onLogin(String username, String password) {
        System.out.println("Login clicked: " + username);
    }

    public void onCreateAccount(String username, String password, String confirmPassword) {
        System.out.println("Create Account clicked: " + username);
    }

    public void onSaveProfile(String username, String email,
                              String currentPassword, String newPassword, String confirmPassword) {
        System.out.println("Save Profile clicked: " + username);
    }
}