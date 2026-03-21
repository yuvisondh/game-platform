package ca.ucalgary.seng300.validation.account.stubs;

import java.util.HashMap;

public class CredentialsStoreStub {
    private HashMap<String, UserCredentials> credentialsStore = new HashMap<>();

    public boolean saveCredentials(UserCredentials credentials) {
        credentialsStore.put(credentials.username, credentials);
        return true;
    }

    public boolean deleteCredentials (String username) {
        if (!credentialsStore.containsKey(username)) {
            return false;
        }
        credentialsStore.remove(username);
                return true;
    }


    public String hashPassword(String password) {
        return null;
    }

}
