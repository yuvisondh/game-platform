package ca.ucalgary.seng300.validation.account.stubs;

import ca.ucalgary.seng300.Config;

import java.util.HashMap;

public class TokenManager {
    private HashMap<String, SessionToken> tokenStore = new HashMap<>();

    public SessionToken getToken(String username) {
        return tokenStore.get(username);
    }

    public boolean writeToken(String username, SessionToken token) {
        tokenStore.put(username, token);
        return true;
    }

    public boolean removeToken(String username) {
        if (!tokenStore.containsKey(username)) {
            return false;
        }
        tokenStore.remove(username);
        return true;
    }

    public boolean isExpired(SessionToken token) {
        long currentTime = System.currentTimeMillis();
        return (currentTime - token.createdAt) > Config.TOKEN_EXPIRE_DAY * 24 * 60 * 60 * 1000L;
    }
}
