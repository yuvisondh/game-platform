package ca.ucalgary.seng300.views;

import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javafx.scene.web.WebEngine;
import javafx.stage.Stage;
import java.net.URL;

public class ResultsView {

    private Stage stage;

    public ResultsView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        WebView webView = new WebView();
        WebEngine webEngine = webView.getEngine();

        URL url = getClass().getResource("/views/results.html");
        webEngine.load(url.toExternalForm());

        Scene scene = new Scene(webView, 1440, 1024);
        stage.setScene(scene);
        stage.show();
    }
}