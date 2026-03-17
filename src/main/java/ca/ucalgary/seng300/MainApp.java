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

        String url = getClass().getResource(
                "/ca/ucalgary/seng300/views/results.html"
        ).toExternalForm();
        engine.load(url);

        ResultsBridge bridge = new ResultsBridge(engine);

        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                netscape.javascript.JSObject window =
                        (netscape.javascript.JSObject) engine.executeScript("window");
                window.setMember("javaApp", bridge);
            }
        });

        Scene scene = new Scene(webView, 1440, 1024);
        stage.setTitle("Game Results");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
