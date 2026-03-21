package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Auth.Res;
import ca.ucalgary.seng300.network.message.Payload.Auth.Req;

public class AuthHandler implements Handler<Req, Res> {
    @Override
    public Res handle(Req req) {
        return switch (req) {
            case Req.Login  r -> AuthHandler.handleLogin(r);
            case Req.Logout r -> AuthHandler.handleLogout(r);
            case Req.Signup r -> AuthHandler.handleSignUp(r);
        };
    }

    private static Res.Login handleLogin(Req.Login login) { return null; }

    private static Res.Logout handleLogout(Req.Logout logout) { return null; }

    private static Res.Signup handleSignUp(Req.Signup signIn) { return null; }
}
