package ca.ucalgary.seng300.validation.account.stubs;

import java.util.HashMap;

public class TokenManager {
    private HashMap<String, SessionToken> tokenStore = new HashMap<>();

    public SessionToken getToken(String username) {
        return tokenStore.get(username);
    }

    private boolean writeToken(String username, SessionToken token) {
        tokenStore.put(username, token);
        return true;
    }
}
