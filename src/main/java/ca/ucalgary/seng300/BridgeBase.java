package ca.ucalgary.seng300;

import ca.ucalgary.seng300.network.Client;
import javafx.application.Platform;
import javafx.scene.web.WebEngine;

public abstract class BridgeBase {
    protected final WebEngine engine;

    public BridgeBase(WebEngine engine) {
        this.engine = engine;
    }

    public void navigateTo(String page) {
        var resource = getClass().getResource("/ca/ucalgary/seng300/views/" + page);
        if (resource == null) {
            System.out.println("Could not find page: " + page);
            return;
        }
        String url = resource.toExternalForm();
        Platform.runLater(() -> engine.load(url));
    }

    public void log(String message) {
        System.out.println("[JS]: " + message);
    }
}
