package ca.ucalgary.seng300.network.handler;

import ca.ucalgary.seng300.network.message.Payload;
import ca.ucalgary.seng300.network.message.Message;

public class AuthHandler implements MessageHandler<Payload.Auth> {
    public Message handle(Payload.Auth payload) {
        return switch (payload) {
            case Payload.Auth.LoginReq login -> AuthHandler.handleLogin(login);
            case Payload.Auth.LogoutReq logout -> AuthHandler.handleLogout(logout);
            default -> throw new IllegalArgumentException("Unknown payload type: " + payload.getClass());
        };
    }

    private static Message handleLogin(Payload.Auth.LoginReq login) {
        return null;
    }

    private static Message handleLogout(Payload.Auth.LogoutReq logout) {
        return null;
    }
}

