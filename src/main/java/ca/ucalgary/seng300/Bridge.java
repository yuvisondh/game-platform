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
        engine.executeScript("updateDashboardUI('" + username + "')");    }

    //Include functionality for buttons
}
