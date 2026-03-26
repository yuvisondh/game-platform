package ca.ucalgary.seng300.network.handler.server;

import java.util.function.Consumer;

import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.network.message.Payload;
import ca.ucalgary.seng300.network.message.Payload.Auth.Req;
import ca.ucalgary.seng300.network.message.Payload.Auth.Res;
import ca.ucalgary.seng300.platformcore.Player;

public class AuthHandler extends ServerHandler<Req, Res> {
    private final AccountDatabase accountDatabase;
    private Consumer<Player> onLogin;

    public void setOnLogin(Consumer<Player> cb) {
        this.onLogin = cb;
    }

    public AuthHandler(AccountDatabase accountDatabase) {
        this.accountDatabase = accountDatabase;
    }

    @Override
    public Res handle(Req req) {
        return switch (req) {
            case Req.Login r  -> handleLogin(r);
            case Req.Logout r -> handleLogout(r);
            case Req.Signup r -> handleSignUp(r);
        };
    }

    private Res handleLogin(Req.Login login) {
        String username = login.username();
        String password = login.password();

        // TODO:
        // Call validation here once the validation branch is merged.
        // Example flow:
        // 1. validate username/password
        // 2. if invalid -> return new Payload.Error(...)
        // 3. if valid -> create/load player
        // 4. call onLogin.accept(player)
        // 5. return new Res.Login(token)

        if (username == null || password == null) {
            return new Payload.Error("Username and password are required.");
        }

        if (username.isBlank() || password.isBlank()) {
            return new Payload.Error("Username and password cannot be empty.");
        }

        Player player = accountDatabase.getData();

        if (player != null && onLogin != null) {
            onLogin.accept(player);
        }

        // Temporary placeholder until validation/token logic is merged
        return new Payload.Error("Login validation not integrated yet.");
    }

    private Res.Logout handleLogout(Req.Logout logout) {
        // TODO: integrate logout validation/token ending
        return null;
    }

    private Res.Signup handleSignUp(Req.Signup signUp) {
        // TODO: integrate signup validation/account creation
        return null;
    }
}