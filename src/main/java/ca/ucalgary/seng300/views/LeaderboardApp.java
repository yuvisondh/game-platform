package ca.ucalgary.seng300.views;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LeaderboardApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/views/leaderboard-host.fxml")
        );

        Scene scene = new Scene(loader.load(), 1400, 900);

        stage.setTitle("Leaderboard Statistics");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}