package ca.ucalgary.seng300;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.util.logging.Logger;

import ca.ucalgary.seng300.logger.Logging;
import ca.ucalgary.seng300.network.Client;

public class MainApp extends Application {
    boolean loggedIn = false; // TODO: actually calls validation to get token
    private static Client client;
    private static final Logger logger = Logging.getLogger("MainApp");
    private static Boolean runLocal = true;

    @Override
    public void start(Stage stage) {
        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();

        try {
            if (runLocal) {
                client = new Client("localhost");
            } else {
                client = new Client();
            }
            client.connect(true);
        } catch (Exception e) {
            logger.severe("Failed to initialize network client: " + e.getMessage());
            return;
        }

        // Load HTML file from resources
        String url;
        try {
            if (!loggedIn) {
                url = getClass().getResource("/ca/ucalgary/seng300/views/login-signup.html").toExternalForm();
                engine.load(url);
            } else {
                url = getClass().getResource("/ca/ucalgary/seng300/views/dashboard.html").toExternalForm();
                engine.load(url);
            }
        } catch (Exception e) {
            url = getClass().getResource("/ca/ucalgary/seng300/views/404.html").toExternalForm();
            engine.load(url);
            System.err.println("File not found.");
            // call error handler and try again
        }

        Bridge bridge = new Bridge(engine, client);
        PostGameResultsBridge pgrBridge = new PostGameResultsBridge(engine, client);

        // Inject Java bridge once the page finishes loading
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                netscape.javascript.JSObject window = (netscape.javascript.JSObject) engine.executeScript("window");
                window.setMember("javaApp", bridge);

                bridge.sendLeaderboardData();
                bridge.sendUserStats();
                bridge.sendSeasonProgress();

                // TODO: call platform core to get usernames to display
                // call send usernames
                bridge.sendUsernames("theGuy01", "phantomx2023");

            }
        });

        Scene scene = new Scene(webView, 1200, 800);
        stage.setTitle("SENG300 App");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--local")) {
            logger.info("Running in local mode");
            runLocal = true;
        }
        launch(args);
    }
}
