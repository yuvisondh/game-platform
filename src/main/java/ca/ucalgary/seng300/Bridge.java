package ca.ucalgary.seng300;

import javafx.application.Platform;
import javafx.scene.web.WebEngine;

public class Bridge {
    private WebEngine engine;

    public Bridge(WebEngine engine){
        this.engine = engine;
    }

    public void navigateTo(String page){
        String url = getClass().getResource("/ca/ucalgary/seng300/views/").toExternalForm();
        Platform.runLater(() -> engine.load(url + page));
    }

    public void setUsername(String username){
        //call function from platform core to get username
        engine.executeScript("updateDashboardUI('" + username + "')");    }

    public void handleNavigation(String action){
        Platform.runLater(() -> {
            switch(action){
                case "PROFILE":
                    navigateTo("profile.html");
                    break;
                case "LOBBY":
                    navigateTo("lobby.html");
                    break;
                case "LEADERBOARD":
                    navigateTo("leaderboard.html");
                    break;
                case "LOGOUT":
                    navigateTo("login.html");
                    break;
                default:
                    System.out.println("Unknown action: " + action);
            }
        });
    }

}
