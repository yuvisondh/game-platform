package ca.ucalgary.seng300.network.handler.server;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.database.LeaderboardDatabase;
import ca.ucalgary.seng300.network.message.Payload.Auth.Req;
import ca.ucalgary.seng300.network.message.Payload.Auth.Res;
import ca.ucalgary.seng300.network.ClientData;
import ca.ucalgary.seng300.network.message.Payload.Error;
import ca.ucalgary.seng300.platformcore.Leaderboard;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.PlayerStats;
import ca.ucalgary.seng300.validation.account.AccountDatabaseManager;
import ca.ucalgary.seng300.validation.account.AccountValidation;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.account.results.AccountCreationResult;
import ca.ucalgary.seng300.validation.account.results.AccountValidationResult;
import ca.ucalgary.seng300.validation.account.results.ValidationResult;
import ca.ucalgary.seng300.validation.account.stubs.UserCredentials;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;

public class AuthHandler extends ServerHandler<Req, Res> {
    private final AccountDatabase accountDatabase;
    private final LeaderboardDatabase leaderboardDatabase;

    private BiConsumer<Player, SessionToken> onLogin;

    public void setOnLogin(BiConsumer<Player, SessionToken> cb) { this.onLogin = cb; }
    
    public AuthHandler(
        AccountDatabase accountDatabase,
        LeaderboardDatabase leaderboardDatabase
    ) {
        this.accountDatabase = accountDatabase;
        this.leaderboardDatabase = leaderboardDatabase;
    }

    @Override
    public Res handle(Req req, ClientData clientData) {
        return switch (req) {
            case Req.Login      r -> handleLogin(r);
            case Req.Logout     r -> handleLogout(r);
            case Req.Signup     r -> handleSignUp(r);
            case Req.LoginToken r -> handleLoginToken(r);
        };
    }

    private void loadOnLogin(SessionToken token) {
        Player player = new Player(token.userID);
        Leaderboard leaderboard = leaderboardDatabase.getData();
        PlayerStats stat = leaderboard.getPlayerStats(token.userID);
        player.setStats(stat);

        this.onLogin.accept(player, token);
    }

    private Res handleLogin(Req.Login login) {
        String username = login.username();
        String password = login.password();

        AccountValidationResult result = accountDatabase.getData().getAccountValidation().validateLogin(username, password);

        if (!result.isValid) {
            return new Error(result.message);
        }
        
        AccountDatabaseManager manager = accountDatabase.getData();
        UserCredentials creds = manager.getUserCredentials(username);
        SessionToken token = manager.getSessionToken(creds.profile.userID);

        loadOnLogin(token);

        accountDatabase.save();

        return new Res.Login(token);
    }

    private Res handleLogout(Req.Logout logout) {
        // TODO: integrate logout flow later
        return new Error("Logout not integrated yet.");
    }

    private Res handleSignUp(Req.Signup signUp) {
        String username = signUp.username();
        String password = signUp.password();
        
        AccountCreationResult result = accountDatabase.getData().createAccount(username, password);
        if (!result.success) {
            return new Error(result.message);
        }
        Leaderboard leaderboard = leaderboardDatabase.getData();
        leaderboard.addPlayer(result.userProfile.userID);

        accountDatabase.save();
        leaderboardDatabase.save();
        return new Res.Signup();
    }

    private Res handleLoginToken(Req.LoginToken loginToken) {
        SessionToken token = loginToken.token();
        AccountValidation tokenManager = accountDatabase.getData().getAccountValidation();
        ValidationResult result = tokenManager.validateToken(token);
        if (!result.isValid) {
            return new Error(result.message);
        }
        
        loadOnLogin(token);
        return new Res.LoginToken();
    }
}
