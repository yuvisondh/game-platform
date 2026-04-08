package ca.ucalgary.seng300;

import ca.ucalgary.seng300.network.handler.client.LeaderboardHandler;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;


import java.util.logging.Logger;

import ca.ucalgary.seng300.database.Database;
import ca.ucalgary.seng300.database.SessionStore;
import ca.ucalgary.seng300.logger.Logging;
import ca.ucalgary.seng300.network.Client;
import ca.ucalgary.seng300.network.handler.client.AuthHandler;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;

public class MainApp extends Application {
    private static boolean loggedIn = false;
    private static Client client;
    private static final Logger logger = Logging.getLogger("MainApp");
    private static Boolean runLocal = true;
    private static SessionStore sessionDb = Database.getInstance(SessionStore.class);
    private static String serverIp;

    private static WebView webView;
    private static WebEngine engine;
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        webView = new WebView();
        engine = webView.getEngine();
        primaryStage = stage;

        try {
            if (runLocal) {
                client = new Client("localhost");
            } else if (serverIp != null) {
                client = new Client(serverIp);
            } else {
                client = new Client();
            }
            client.connect(true);
        } catch (Exception e) {
            logger.severe("Failed to initialize network client: " + e.getMessage());
            return;
        }

        sessionDb.connect();

        SessionToken token = sessionDb.getData();
        AuthHandler authHandler = client.router.getHandler(AuthHandler.class);
        authHandler.loginWithToken(token);

        // Could show loading screen here while waiting for response
        
        authHandler.setOnLoginToken(r -> {
            logger.info("Login with token successful");
            loggedIn = true;
            Platform.runLater(() -> {
                loadAndInit();
            });
        });

        authHandler.setOnError(e -> {
            logger.warning("Token is invalid, login manually, " + e.message());
            loggedIn = false;
            // clear error handler to used for others failure
            // could be making different errors for different handler but this is simpler for now
            authHandler.setOnError(null); 

            Platform.runLater(() -> {
                loadAndInit();
            });

        });
    }

    public void loadAndInit() {
        // Load HTML file from resources
        String url;
        try {
            if (!loggedIn) {
                url = getClass().getResource("/ca/ucalgary/seng300/views/login-signup.html").toExternalForm();
                engine.load(url);
            } else {
                url = getClass().getResource("/ca/ucalgary/seng300/views/dashboard.html").toExternalForm();
                engine.load(url);
            }
        } catch (Exception e) {
            url = getClass().getResource("/ca/ucalgary/seng300/views/404.html").toExternalForm();
            engine.load(url);
            System.err.println("File not found.");
            // call error handler and try again
        }

        Bridge bridge = new Bridge(engine);
        PostGameResultsBridge pgrBridge = new PostGameResultsBridge(engine, client);
        GameBridge gameBridge = new GameBridge(engine, client);
        LobbyBridge lobbyBridge = new LobbyBridge(engine, client, sessionDb, gameBridge);
        LeaderboardBridge leaderboardBridge = new LeaderboardBridge(engine, client);

        bridge.attachBridge();
        pgrBridge.attachBridge();
        lobbyBridge.attachBridge();
        gameBridge.attachBridge();
        leaderboardBridge.attachBridge();

        // Inject Java bridge once the page finishes loading
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                netscape.javascript.JSObject window = (netscape.javascript.JSObject) engine.executeScript("window");
                window.setMember("javaApp", bridge);
                window.setMember("javaLobby", lobbyBridge);
                window.setMember("javaLeaderboard", leaderboardBridge);
                lobbyBridge.sendLobbyData();

                bridge.sendLeaderboardData();
                bridge.sendUserStats();
                bridge.sendSeasonProgress();

                // TODO: call platform core to get usernames to display
                // call send usernames
                bridge.sendUsernames("theGuy01", "phantomx2023");

            }
        });

        Scene scene = new Scene(webView, 1200, 800);
        primaryStage.setTitle("SENG300 App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            String arg = args[0].trim().toLowerCase();
            if (args[0].equals("auto")){
                runLocal = false;
                serverIp = null;
            } else if (!arg.equals("local")) {
                runLocal = false;
                serverIp = args[0];
            }
        }
        launch(args);
    }
}
