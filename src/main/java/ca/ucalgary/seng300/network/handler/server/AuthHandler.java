package ca.ucalgary.seng300.network.handler.server;

import java.util.function.Consumer;

import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.database.LeaderboardDatabase;
import ca.ucalgary.seng300.network.message.Payload.Auth.Req;
import ca.ucalgary.seng300.network.message.Payload.Auth.Res;
import ca.ucalgary.seng300.network.message.Payload.Error;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.validation.account.AccountDatabaseManager;
import ca.ucalgary.seng300.validation.account.results.AccountCreationResult;
import ca.ucalgary.seng300.validation.account.stubs.UserCredentials;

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

        // TODO:
        // Later, call the merged validation/account classes here.
        // On successful validation:
        // 1.load/create the correct Player
        // 2.call onLogin.accept(player)
        // 3.return new Res.Login(token)

        AccountDatabaseManager manager = accountDatabase.getData();
        AccountCreationResult result = manager.createAccount(username, password);
        if (!result.success) {
            return new Error(result.message);
        }
        Player player = new Player(result.userID);
        // TODO: Load player profile and stats from the database and set it to the player object here.

        this.onLogin.accept(player);

        return new Res.Login(result.token);
    }

    private Res handleLogout(Req.Logout logout) {
        // TODO: integrate logout flow later
        return new Error("Logout not integrated yet.");
    }

    private Res handleSignUp(Req.Signup signUp) {
        // TODO: integrate signup flow later
        return new Error("Signup not integrated yet.");
    }

    private Res handleValidateToken(Req.ValidateToken validate) {
        return new Error("Token validation not integrated yet.");
    }
}
