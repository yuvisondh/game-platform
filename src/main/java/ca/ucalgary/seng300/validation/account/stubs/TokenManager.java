package ca.ucalgary.seng300.validation.account.stubs;

import java.io.Serializable;
import java.util.HashMap;

public class TokenManager implements Serializable {
    private HashMap<String, SessionToken> tokenStore = new HashMap<>();

    public HashMap<String, SessionToken> getTokenStore() {
        return tokenStore;
    }

    public SessionToken getToken(String userId) {
        return tokenStore.get(userId);
    }

    public boolean writeToken(String userId, SessionToken token) {
        tokenStore.put(userId, token);
        return true;
    }

    public boolean removeToken(String userId) {
        if (!tokenStore.containsKey(userId)) {
            return false;
        }
        tokenStore.remove(userId);
        return true;
    }

    public boolean hasToken(SessionToken token) {
        return tokenStore.containsValue(token);
    }
}
