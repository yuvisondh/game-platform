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

        // Listen for button clicks coming from JavaScript
        webEngine.setOnAlert(event -> {
            String action = event.getData();
            switch (action) {
                case "rematch" -> handleRematch();
                case "lobby" -> handleReturnToLobby();
                case "dashboard" -> handleReturnToDashboard();
            }
        });

        Scene scene = new Scene(webView, 1440, 1024);
        stage.setScene(scene);
        stage.show();
    }

    // Stub - will be connected to Platform Core later
    private void handleRematch() {
        System.out.println("Rematch requested - stub");
    }

    // Stub - will be connected to Platform Core later
    private void handleReturnToLobby() {
        System.out.println("Return to lobby - stub");
    }

    // Stub - will be connected to Platform Core later
    private void handleReturnToDashboard() {
        System.out.println("Return to dashboard - stub");
    }
}