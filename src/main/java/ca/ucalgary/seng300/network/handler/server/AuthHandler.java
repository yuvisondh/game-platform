package ca.ucalgary.seng300.network.handler.server;

import java.util.function.Consumer;

import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.database.LeaderboardDatabase;
import ca.ucalgary.seng300.network.message.Payload.Auth.Req;
import ca.ucalgary.seng300.network.message.Payload.Auth.Res;
import ca.ucalgary.seng300.platformcore.Player;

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

    private Res.Login handleLogin(Req.Login login) { return null; }

    private Res.Logout handleLogout(Req.Logout logout) { return null; }

    private Res.Signup handleSignUp(Req.Signup signIn) { return null; }

    private Res.ValidateToken handleValidateToken(Req.ValidateToken validate) { return null; }
}
