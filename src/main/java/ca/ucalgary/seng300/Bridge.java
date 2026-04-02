// Bridge Between JS and Java
package ca.ucalgary.seng300;

import ca.ucalgary.seng300.lobby.LobbyEntry;
import ca.ucalgary.seng300.lobby.LobbyStubData;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;

import java.util.List;
import static ca.ucalgary.seng300.lobby.GameType.CONNECTFOUR;
import static ca.ucalgary.seng300.lobby.GameType.TICTACTOE;

public class Bridge {
    private WebEngine engine;

    public Bridge(WebEngine engine) {
        this.engine = engine;
    }

    // Called from JavaScript
    public void navigateTo(String page) {
        String url = getClass().getResource("/ca/ucalgary/seng300/views/" + page).toExternalForm();
        javafx.application.Platform.runLater(() -> engine.load(url));
    }

    // Called from JavaScript
    public void log(String message) {
        System.out.println("[JS]: " + message);
    }

    public void sendUsernames(String u1, String u2) {
        engine.executeScript("startGame('" + u1 + "', '" + u2 + "')");
    }

    public void validateMove(String gameType, String gameState,
                             int row, int column,
                             String playerIds, String currentTurnId) {
        // call validations logic here
        boolean validate; // = call validation function here
        engine.executeScript("applyMove(" + (row * 3 + column) + ")");
        // if invalid:
        // engine.executeScript("onInvalidMove('reason')");
    }

    public void validateWinState(String gameType, String gameState) {
        // call validation logic here
        // if win: engine.executeScript("onWinDetected('username')");
        // if draw: engine.executeScript("onDrawDetected()");
    }

    /* Calls Offering Draw Validation and PC logic */
    public void offerDraw(String gameType, String gameState, String player) {
        System.out.println("Opponent is offering Draw");
    }

    /* Calls resign PC and Validation Logic */
    public void resign(String gameType, String player) {

    }

    public void sendLobbyData() {
        // pulls data from LobbyStubData to the variable "entries"
        List<LobbyEntry> entries = LobbyStubData.getLobbyEntries();

        // performs some kind of action on "entries"
        engine.executeScript("renderLobbies(" + convertEntriesToJsArray(entries) + ");");
    }

    // tool to turn Lobby entries into JavaScript arrays.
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
                case "DASHBOARD":
                    navigateTo("dashboard.html");
                    break;
                default:
                    navigateTo("dashboard.html");
                    engine.executeScript("window.alert('The page you want to go to doesnt exist')");
                    System.out.println("Unknown action: " + action);
            }
        });


    }
}

