package ca.ucalgary.seng300;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();

        // Load HTML file from resources
        String url;
        try {
            url = getClass().getResource("/ca/ucalgary/seng300/views/login-signup.html").toExternalForm();
            engine.load(url);
        } catch (NullPointerException e) {
            url = getClass().getResource("/ca/ucalgary/seng300/views/404.html").toExternalForm();
            System.err.println("Null ptr exception. File not found.");

            // call error handler and try again
        }

        Bridge bridge = new Bridge(engine);
        lobbyBridge lobbyBridge = new lobbyBridge(engine);

        // Inject Java bridge once the page finishes loading
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                netscape.javascript.JSObject window = (netscape.javascript.JSObject) engine.executeScript("window");
                window.setMember("javaApp", bridge);
                window.setMember("javaLobby", lobbyBridge);

                bridge.sendUsernames("theGuy01", "phantomx2023");

            }
        });

        Scene scene = new Scene(webView, 1200, 800);
        stage.setTitle("SENG300 App");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}