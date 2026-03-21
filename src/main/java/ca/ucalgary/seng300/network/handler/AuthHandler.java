package ca.ucalgary.seng300.network.handler;

import ca.ucalgary.seng300.network.message.Payload;

public class AuthHandler {
    public static Payload handle(Payload.Auth payload) {
        return switch (payload) {
            case Payload.Auth.LoginReq req -> AuthHandler.handleLogin(req);
            case Payload.Auth.LogoutReq req -> AuthHandler.handleLogout(req);
            case Payload.Auth.SignupReq req -> AuthHandler.handleSignUp(req);

            default -> throw new IllegalArgumentException("Unknown Auth payload type: " + payload.getClass());
        };
    }

    private static Payload.Auth.LoginRes handleLogin(Payload.Auth.LoginReq login) { return null; }

    private static Payload.Auth.LogoutRes handleLogout(Payload.Auth.LogoutReq logout) { return null; }

    private static Payload.Auth.SignupRes handleSignUp(Payload.Auth.SignupReq signIn) { return null; }
}
