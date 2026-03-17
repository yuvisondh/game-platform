package ca.ucalgary.seng300;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import ca.ucalgary.seng300.views.ResultsView;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        ResultsView resultsView = new ResultsView(stage);
        resultsView.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}