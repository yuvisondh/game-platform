package ca.ucalgary.seng300;
import ca.ucalgary.seng300.database.SessionStore;
// import ca.ucalgary.seng300.platformcore.*; //Stubbing the import needed for methods that will be called from platform core
import ca.ucalgary.seng300.lobby.LobbyEntry;

import ca.ucalgary.seng300.lobby.LobbyStubData;
import ca.ucalgary.seng300.network.Client;
import ca.ucalgary.seng300.network.handler.client.AuthHandler;
import ca.ucalgary.seng300.network.handler.client.LobbyHandler;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.LobbyRoom;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

import ca.ucalgary.seng300.network.handler.client.ProfileHandler;

import java.util.List;

public class LobbyBridge extends BridgeBase {
    private AuthHandler authHandler;
    private LobbyHandler lobbyHandler;
    private SessionStore sessionDb;
    private ProfileHandler profileHandler;
    private GameBridge gameBridge;

    // UI-managed states
    private UserID id;
    private String gameType;
    private String username;

    public LobbyBridge(WebEngine engine, Client client, SessionStore sessionDb, GameBridge gameBridge) {
        super(engine);
        this.authHandler = client.router.getHandler(AuthHandler.class);
        this.lobbyHandler = client.router.getHandler(LobbyHandler.class);
        this.sessionDb = sessionDb;
        this.profileHandler = client.router.getHandler(ProfileHandler.class);
        this.id = sessionDb.getData().userID;
        this.gameBridge = gameBridge;
        setUpHandlers();
    }

    public void attachBridge() {
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaLobby", this);
            }
        });
    }

    public void setUpHandlers() {
        setUpAuth();
        setUpLobby();
        setUpProfile();
    }

    public void setUpLobby(){
        lobbyHandler.setOnCreate(res -> {
            Platform.runLater(() -> {
                LobbyRoom room = res.lobby();
                String joinCode = room.getJoinCode();
                gameType = room.getGameType().toString();

                // Listen for the waiting room to finish loading
                engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                    if (newState == Worker.State.SUCCEEDED) {
                        String command = String.format("setUpGame('%s', '%s','%s',[['%s', '%s']], '%s')", username, joinCode, gameType, username, id.id(), id.id());
                        System.out.println("Executing script: " + command);
                        engine.executeScript(command);
                        engine.executeScript("setAsHost()");
                    }
                });

                handleNavigation("WAITINGROOM");
            });
        });

        lobbyHandler.setOnJoin(res -> {
            Platform.runLater(() -> {
                UserID playerJoined = res.playerJoin();
                LobbyRoom room = res.lobby();
                String joinCode = room.getJoinCode();
                gameType = room.getGameType().toString();
                StringBuilder sb = new StringBuilder("[");
                String[] players = room.getPlayers().stream().map(p -> p.getUsername()).toArray(String[]::new);
                UserID[] playerIds = room.getPlayers().stream().map(p -> p.getID()).toArray(UserID[]::new);

                for (int i = 0; i < players.length; i++) {
                    sb.append("[\"")
                    .append(escapeJs(players[i]))
                    .append("\", \"")
                    .append(escapeJs(playerIds[i].id()))
                    .append("\"]");
                    if (i < players.length - 1) sb.append(",");
                }
                sb.append("]");

                engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                    if (newState == Worker.State.SUCCEEDED) {
                        String hostId = room.getHostID().id();
                        String command = String.format("setUpGame('%s', '%s','%s',%s, '%s')",
                                escapeJs(username),
                                escapeJs(joinCode), escapeJs(gameType), sb.toString(), escapeJs(hostId));

                        System.out.println("Executing script: " + command);
                        engine.executeScript(command);
                    }
                });
                if (playerJoined.equals(id)) {
                    handleNavigation("WAITINGROOM");
                } else {
                    String hostId = room.getHostID().id();
                    String command = String.format("updatePlayerList('%s', %s, '%s')", escapeJs(username), sb.toString(), escapeJs(hostId));
                    System.out.println("Executing script: " + command);
                    engine.executeScript(command);
                }
            });
        });

        lobbyHandler.setOnStart(res -> {
            Platform.runLater(() -> {
                engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                    if (newState == Worker.State.SUCCEEDED) {
                        gameBridge.setMyId(id);
                        gameBridge.onStart();
                    }
                });
                handleNavigation(gameType);
            });
        });

        lobbyHandler.setOnLeave(res -> {});

        lobbyHandler.setOnList(res -> {});

        lobbyHandler.setOnError(err -> {
            Platform.runLater(() -> {
                String msg = escapeJs(err.message());
                engine.executeScript("onLobbyError('" + msg + "')");
            });
        });
        lobbyHandler.setOnRematchVote(res -> {});
        lobbyHandler.setOnAllReady(res -> {
        });
        lobbyHandler.setOnReturnedLobby(res -> {});
        lobbyHandler.setOnReturnedDashboard(res -> {});
    }

    public void onCreateLobby(String selectedGame) {
        GameType type = selectedGame.equals("Tic Tac Toe") ? GameType.TICTACTOE : GameType.CONNECTFOUR;
        lobbyHandler.createLobby(type);
    }

    public void onLobbyJoin(String joinCode) {
        lobbyHandler.joinLobby(null, joinCode);
    }

    public void setUpAuth() {
        authHandler.setOnSignup(res -> {
            Platform.runLater(() -> {
                engine.executeScript("onSignupSuccess()");
            });
        });

        authHandler.setOnLogin(res -> {
            Platform.runLater(() -> {
                UserID userId = res.id();
                this.id = userId;
                SessionToken token = sessionDb.getData();
                SessionToken returnToken = res.token();
                token.setToken(returnToken);
                sessionDb.save();
                handleNavigation("DASHBOARD");
            });
        });

        authHandler.setOnError(err -> {
            Platform.runLater(() -> {
                String msg = escapeJs(err.message());
                engine.executeScript("onAuthFail('" + msg + "')");
            });
        });
    }
    public void setUpProfile() {
        profileHandler.setOnGetProfile((res) -> {
            Platform.runLater(() -> {
               this.username = res.profile().username;
               engine.executeScript("updateDashboardUI('" + res.profile().username + "')");
            });
        });

        profileHandler.setOnGetStats((res) -> {
            System.out.println("inside set on get stats");
            int tttWins = res.stat().getStatsForGame(GameType.TICTACTOE).getWins();
            int tttLosses = res.stat().getStatsForGame(GameType.TICTACTOE).getLosses();
            int tttDraws = res.stat().getStatsForGame(GameType.TICTACTOE).getDraws();
            int tttELO = res.stat().getStatsForGame(GameType.TICTACTOE).getEloRating();
            int tttTotalGames = res.stat().getStatsForGame(GameType.TICTACTOE).getTotalGames();
            double tttWinRate = res.stat().getStatsForGame(GameType.TICTACTOE).getWinRate();

            int c4Wins = res.stat().getStatsForGame(GameType.CONNECTFOUR).getWins();
            int c4Losses = res.stat().getStatsForGame(GameType.CONNECTFOUR).getLosses();
            int c4Draws = res.stat().getStatsForGame(GameType.CONNECTFOUR).getDraws();
            int c4ELO = res.stat().getStatsForGame(GameType.CONNECTFOUR).getEloRating();
            int c4TotalGames = res.stat().getStatsForGame(GameType.CONNECTFOUR).getTotalGames();
            double c4WinRate = res.stat().getStatsForGame(GameType.CONNECTFOUR).getWinRate();

            int wins = tttWins + c4Wins;
            int losses = tttLosses + c4Losses;
            int ELO = (tttELO + c4ELO)/2;
            int totalGames = tttTotalGames + c4TotalGames;
            int draws = tttDraws + c4Draws;
            double winRate = (tttWinRate + c4WinRate)/2;

            Platform.runLater(() -> {
                System.out.println("( username: " + username + ", wins: " + wins + ", losess: " + losses + ", ELO: " + ELO + "," + " TOTAL GAMES " + totalGames + ", WIN RATE " + Math.floor(winRate*100) +")");
                // send (username, elo, wins, losses, draws, totalGames, winRate)
                engine.executeScript("updateViewProfileUsername('" + username + "')");
                engine.executeScript("loadProfile(" + ELO + "," + wins + "," + losses + "," + draws + ", " + totalGames + "," +  Math.floor(winRate*100) +")");
                // send (gameKey, wins, losses, draws, elo, totalGames, winRate)
                engine.executeScript("loadGameStats('ttt'," + tttWins + "," + tttLosses + "," + tttDraws + "," + tttELO + ", " + tttTotalGames + ", " + Math.floor(tttWinRate*100) + ")");
                engine.executeScript("loadGameStats('c4',"  + c4Wins  + "," + c4Losses  + "," + c4Draws + "," + c4ELO + ", " + c4TotalGames + ", " + Math.floor(c4WinRate*100)  + ")" );
            });
        });

        profileHandler.setOnError(err -> {
            Platform.runLater(() -> {
                String msg = escapeJs(err.message());
                engine.executeScript("console.log('" + msg + "')");
            });
        });
        System.out.println("end of set up profile");
    }


    public void onLogin(String username, String password) {
        System.out.println("Login clicked: " + username);
        authHandler.login(username, password);
    }

    public void onCreateAccount(String username, String password) {
        System.out.println("Create Account clicked: " + username);
        authHandler.createAccount(username, password);
    }

    public void setUsername()
    {
        profileHandler.getProfile();
    }

    public void requestProfileData() {
        profileHandler.getStats();
    }

    // Stats Functions

    public void handleNavigation(String action) {
        Platform.runLater(() -> {
            switch (action) {
                case "PROFILE":
                    navigateTo("view-profile.html");
                    break;
                case "LOBBY":
                    navigateTo("lobby.html");
                    break;
                case "LEADERBOARD":
                    navigateTo("leaderboard.html");
                    break;
                case "LOGOUT":
                    navigateTo("login-signup.html");
                    break;
                case "WAITINGROOM":
                    navigateTo("waitingRoom.html");
                    break;
                case "CANCEL":
                    navigateTo("lobbyCreateMatch.html");
                    break;
                case "RETURNPRIVATE":
                    navigateTo("lobbyPrivate.html");
                    break;
                case "TICTACTOE":
                    navigateTo("tictactoe.html");
                    break;
                case "CONNECT4":
                    navigateTo("connect4.html");
                    break;
                case "DASHBOARD":
                    navigateTo("dashboard.html");
                    break;
                case "BACK":
                    navigateTo("lobby.html");
                    break;
                default:
                    System.out.println("Unknown action: " + action);
            }
        });
    }

    public void sendUsernames(String u1, String u2) {
        engine.executeScript("startGame('" + u1 + "', '" + u2 + "')");
    }

    public void startMatch() {
        lobbyHandler.startGame();
    }

    public void sendLobbyData() {
        // pulls data from LobbyStubData to the variable "entries"
        List<LobbyEntry> entries = LobbyStubData.getLobbyEntries();

        // performs some kind of action on "entries"
        engine.executeScript("renderLobbies(" + convertEntriesToJsArray(entries) + ");");
    }

    private String convertEntriesToJsArray(List<LobbyEntry> entries) {
    StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < entries.size(); i++) {
            LobbyEntry entry = entries.get(i);


            sb.append("{")
                    .append("id:\"").append(escapeJs(entry.getID())).append("\",");
            if(entry.getGame() == GameType.TICTACTOE){
                sb.append("game:\"").append("TICTACTOE").append("\",");
            } else if (entry.getGame() == GameType.CONNECTFOUR) {
                sb.append("game:\"").append("CONNECTFOUR").append("\",");
            }
            sb.append("capacity:").append(entry.getCapacity())
                    .append("}");

            if (i < entries.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");
        return sb.toString();
    }

    private String escapeJs(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }

}

