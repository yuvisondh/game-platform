package ca.ucalgary.seng300;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();

        // Load HTML file from resources
        String url = getClass().getResource("/ca/ucalgary/seng300/views/tictactoe.html").toExternalForm();
        engine.load(url);

        Bridge bridge = new Bridge(webEngine);
        bridge.attachBridge();
        bridge.renderLoginUI();

        // Inject Java bridge once the page finishes loading
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                netscape.javascript.JSObject window = (netscape.javascript.JSObject) engine.executeScript("window");
                window.setMember("javaApp", bridge);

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

