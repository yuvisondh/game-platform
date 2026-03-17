package ca.ucalgary.seng300.views;

import ca.ucalgary.seng300.ResultsBridge;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

public class ResultsView {

    private Stage stage;

    public ResultsView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        WebView webView = new WebView();
        WebEngine webEngine = webView.getEngine();

        // Load HTML file
        String url = getClass().getResource(
                "/ca/ucalgary/seng300/views/results.html"
        ).toExternalForm();
        webEngine.load(url);

        // Inject bridge once page loads
        ResultsBridge bridge = new ResultsBridge(webEngine);
        webEngine.getLoadWorker().stateProperty().addListener(
                (obs, oldState, newState) -> {
                    if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                        webEngine.executeScript(
                                "window.javaApp = {" +
                                        "  rematch: function() { }, " +
                                        "  returnToLobby: function() { }, " +
                                        "  returnToDashboard: function() { } " +
                                        "}"
                        );
                    }
                }
        );

        Scene scene = new Scene(webView, 1440, 1024);
        stage.setScene(scene);
        stage.show();
    }
}