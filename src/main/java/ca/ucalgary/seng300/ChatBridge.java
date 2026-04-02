package ca.ucalgary.seng300;

import javafx.application.Platform;
import javafx.scene.web.WebEngine;

public class ChatBridge implements BridgeBase {

    private final WebEngine engine;

    public ChatBridge(WebEngine engine) {
        this.engine = engine;
    }

    @Override
    public void navigateTo(String page) {
        String url = getClass().getResource(
                "/ca/ucalgary/seng300/views/" + page
        ).toExternalForm();
        Platform.runLater(() -> engine.load(url));
    }

    @Override
    public void log(String message) {
        System.out.println("[JS]: " + message);
    }

    public void sendMessage(String message) {
        // TODO: forward to Platform Core once confirmed
        System.out.println("Message sent: " + message);
    }

    public void receiveMessage(String sender, String message) {
        // TODO: call platform core to get real messages
        engine.executeScript("receiveMessage('" + sender + "', '" + message + "')");
    }
}