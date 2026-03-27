package ca.ucalgary.seng300;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;


public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        //Label label = new Label("JavaFX 25 + JDK 25 OK");
        //Scene scene = new Scene(label, 600, 400);
        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();

        // load html
        //engine.load("/ca/ucalgary/seng300/views/lobby.html");
        String url = getClass().getResource("/ca/ucalgary/seng300/views/lobby.html").toExternalForm();
        engine.load(url);

        Bridge bridge = new Bridge(engine);

        // Inject Java bridge once the page finishes loading
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                netscape.javascript.JSObject window = (netscape.javascript.JSObject) engine.executeScript("window");
                window.setMember("javaApp", bridge);

                bridge.sendLobbyData();
            }
        });

        stage.setScene(new Scene(webView, 1200, 800));
        //stage.setScene(scene);
        //stage.setTitle("Starter");
        stage.setTitle("Lobby");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
