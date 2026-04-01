package ca.ucalgary.seng300.validation.account.stubs;

import java.util.HashMap;

public class TokenManager {
    private static HashMap<String, SessionToken> tokenStore = new HashMap<>();

    public static SessionToken getToken(String username) {
        return tokenStore.get(username);
    }

    public static boolean writeToken(String username, SessionToken token) {
        tokenStore.put(username, token);
        return true;
    }

    public static boolean removeToken(String username) {
        if (!tokenStore.containsKey(username)) {
            return false;
        }
        tokenStore.remove(username);
        return true;
    }
}
