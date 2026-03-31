package ca.ucalgary.seng300.network.handler.server;

import java.util.function.Consumer;

import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.database.LeaderboardDatabase;
import ca.ucalgary.seng300.network.message.Payload.Auth.Req;
import ca.ucalgary.seng300.network.message.Payload.Auth.Res;
import ca.ucalgary.seng300.network.message.Payload.Error;
import ca.ucalgary.seng300.platformcore.Leaderboard;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.PlayerStats;
import ca.ucalgary.seng300.validation.account.results.AccountCreationResult;
import ca.ucalgary.seng300.validation.account.stubs.UserCredentials;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;

public class AuthHandler extends ServerHandler<Req, Res> {
    private final AccountDatabase accountDatabase;
    private final LeaderboardDatabase leaderboardDatabase;

    private Consumer<Player> onLogin;

    public void setOnLogin(Consumer<Player> cb) { this.onLogin = cb; }
    
    public AuthHandler(
        AccountDatabase accountDatabase,
        LeaderboardDatabase leaderboardDatabase
    ) {
        this.accountDatabase = accountDatabase;
        this.leaderboardDatabase = leaderboardDatabase;
    }

    @Override
    public Res handle(Req req) {
        return switch (req) {
            case Req.Login          r -> handleLogin(r);
            case Req.Logout         r -> handleLogout(r);
            case Req.Signup         r -> handleSignUp(r);
            case Req.ValidateToken  r -> handleValidateToken(r);
        };
    }

    private Res handleLogin(Req.Login login) {
        String username = login.username();
        String password = login.password();

        // Basic request sanity checks for now.
        // Real validation should be plugged in later.
        if (username == null || password == null) {
            return new Error("Username and password are required.");
        }

        if (username.isBlank() || password.isBlank()) {
            return new Error("Username and password cannot be empty.");
        }
        UserCredentials creds = accountDatabase.getData().getUserCredentials(username);
        SessionToken token = accountDatabase.getData().getSessionToken(username);

        Player player = new Player(creds.profile.userID);
        Leaderboard leaderboard = leaderboardDatabase.getData();
        PlayerStats stat = leaderboard.getPlayerStats(creds.profile.userID);
        player.setStats(stat);

        this.onLogin.accept(player);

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

    private Res handleValidateToken(Req.ValidateToken validate) {
        SessionToken token = validate.token();
        if (token == null || token.isExpired()) {
            return new Error("Token is invalid or expired.");
        }
        return new Res.ValidateToken();
    }
}
