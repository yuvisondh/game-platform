package ca.ucalgary.seng300;
import ca.ucalgary.seng300.leaderboard.LeaderboardEntry;
import ca.ucalgary.seng300.leaderboard.LeaderboardStubData;
import ca.ucalgary.seng300.leaderboard.SeasonProgress;
import ca.ucalgary.seng300.leaderboard.UserStats;
// import ca.ucalgary.seng300.platformcore.*; //Stubbing the import needed for methods that will be called from platform core
import ca.ucalgary.seng300.lobby.LobbyEntry;

import ca.ucalgary.seng300.lobby.LobbyStubData;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

import java.util.List;

import static ca.ucalgary.seng300.lobby.GameType.CONNECTFOUR;
import static ca.ucalgary.seng300.lobby.GameType.TICTACTOE;


public class lobbyBridge extends BridgeBase {

    public lobbyBridge(WebEngine engine) {
        super(engine);
    }

    public void attachBridge() {
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaLobby", this);

                if(currentLobbyId != null && engine.getLocation().contains("lobbyWait.html")){
                    engine.executeScript("setLobbyID('" + escapeJs(currentLobbyId) + "')");
                }
            }
        });
    }

    public void onLogin(String username, String password) {
        System.out.println("Login clicked: " + username);
        navigateTo("dashboard.html");
    }

    public void onCreateAccount(String username, String password, String confirmPassword) {
        System.out.println("Create Account clicked: " + username);
        navigateTo("dashboard.html");
    }

    // Called from JavaScript
    public void navigateTo(String page) {
        String url = getClass().getResource("/ca/ucalgary/seng300/views/" + page).toExternalForm();
        Platform.runLater(() -> engine.load(url));
    }

    /*
    public String getUsername(){
        try {
            return Login.getCurrentUsername();
        } catch (Exception e) {
            System.out.println(e);
            return "Guest";
        }
    }
     */

    // Called from JavaScript
    public void log(String message) {
        System.out.println("[JS]: " + message);
        }

    public void setUsername(String username) {
        engine.executeScript("updateDashboardUI('" + username + "')");
    }

    public void handleNavigation(String action) {
        Platform.runLater(() -> {
            switch (action) {
                case "PROFILE":
                    navigateTo("view-profile.html");
                    break;
                case "LOBBY":
                    navigateTo("lobby.html");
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
                case "DASHBOARD":
                    navigateTo("dashboard.html");
                    break;
                case "BACK":
                    navigateTo("lobby.html");
                    break;
                case "LOBBYWAIT":
                    navigateTo("lobbyWait.html");
                    break;

                default:
                    System.out.println("Unknown action: " + action);
            }
        });
    }

    public void sendUsernames(String u1, String u2) {
        engine.executeScript("startGame('" + u1 + "', '" + u2 + "')");
    }

    public void sendLobbyData() {
        // pulls data from LobbyStubData to the variable "entries"
        List<LobbyEntry> entries = LobbyStubData.getLobbyEntries();

        // performs some kind of action on "entries"
        engine.executeScript("renderLobbies(" + convertEntriesToJsArray(entries) + ");");
    }

    private String convertEntriesToJsArray(List<LobbyEntry> entries) {
    StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < entries.size(); i++) {
            LobbyEntry entry = entries.get(i);


            sb.append("{")
                    .append("id:\"").append(escapeJs(entry.getID())).append("\",");
            if(entry.getGame() == TICTACTOE){
                sb.append("game:\"").append("TICTACTOE").append("\",");
            } else if (entry.getGame() == CONNECTFOUR) {
                sb.append("game:\"").append("CONNECTFOUR").append("\",");
            }
            sb.append("capacity:").append(entry.getCapacity())
                    .append("}");

            if (i < entries.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");
        return sb.toString();
    }

    private String escapeJs(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
    private String currentLobbyId;
    public void joinLobby(String lobbyId){
        this.currentLobbyId = lobbyId;
        navigateTo("waitingRoom2.html");
    }

}

