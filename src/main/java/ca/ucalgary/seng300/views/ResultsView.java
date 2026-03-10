package ca.ucalgary.seng300.views;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class ResultsView {

    private Stage stage;

    public ResultsView(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        Label label = new Label("Results Screen - Work in Progress");
        Scene scene = new Scene(label, 1440, 1024);
        stage.setScene(scene);
        stage.show();
    }
}