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

        // Load leaderboard page from resources
        String url = getClass()
                .getResource("/ca/ucalgary/seng300/views/leaderboard.html")
                .toExternalForm();
        engine.load(url);

        Bridge bridge = new Bridge(engine);

// Inject Java bridge once the page finishes loading
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaApp", bridge);

                bridge.sendLeaderboardData();
                bridge.sendUserStats();
                bridge.sendSeasonProgress();
            }
        });

        Scene scene = new Scene(webView, 1400, 900);
        stage.setTitle("SENG300 App");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}