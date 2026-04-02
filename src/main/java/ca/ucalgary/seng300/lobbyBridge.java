package ca.ucalgary.seng300;
import ca.ucalgary.seng300.leaderboard.LeaderboardEntry;
import ca.ucalgary.seng300.leaderboard.LeaderboardStubData;
import ca.ucalgary.seng300.leaderboard.SeasonProgress;
import ca.ucalgary.seng300.leaderboard.UserStats;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;

import java.util.List;

public class lobbyBridge {
    private final WebEngine engine;

    public lobbyBridge(WebEngine engine) {
        this.engine = engine;
    }

    // Called from JavaScript
    public void navigateTo(String page) {
        String url = getClass().getResource("/ca/ucalgary/seng300/views/" + page).toExternalForm();
        Platform.runLater(() -> engine.load(url));
    }

    public void setUsername(String username){
        //call function from platform core to get username
        engine.executeScript("updateDashboardUI('" + username + "')");    }

    // Called from JavaScript
    public void log(String message) {
        System.out.println("[JS]: " + message);
    }

    public void handleNavigation(String action) {
        Platform.runLater(() -> {
            switch (action) {
                case "PROFILE":
                    navigateTo("profile.html");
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
                    System.out.println("Unknown action: " + action);
            }
        });
    }

    public void sendUsernames(String u1, String u2) {
        engine.executeScript("startGame('" + u1 + "', '" + u2 + "')");
    }

}

