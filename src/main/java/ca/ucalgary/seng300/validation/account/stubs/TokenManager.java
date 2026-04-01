package ca.ucalgary.seng300.validation.account.stubs;

import java.io.Serializable;
import java.util.HashMap;

public class TokenManager implements Serializable {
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
}
