package ca.ucalgary.seng300.validation.account.stubs;

import ca.ucalgary.seng300.validation.account.AccountValidation;
import java.util.HashMap;

public class CredentialsStoreStub {
    private static HashMap<String, UserCredentials> credentialsStore = new HashMap<>();

    // this returns credentials for the given username or null if not found
    public static UserCredentials getCredentials(String username) {
        return credentialsStore.get(username);
    }

    //it will return true if the username is already registered
    public static boolean containsUsername(String username){
        return credentialsStore.containsKey(username);
    }

    // it saves the credentials. returns false if username already exists.
    public static boolean saveCredentials(UserCredentials credentials) {
        if (credentialsStore.containsKey(credentials.username)){
            return false;
        }
        credentialsStore.put(credentials.username,credentials);
        return true;
    }

    // this removes credentials for the given username and returns false if not found
    public static boolean deleteCredentials(String username){
        if (!credentialsStore.containsKey(username)) {
            return false;
        }
        credentialsStore.remove(username);
        return true;
    }

    // it updates the stored username key (for username change)
    public static boolean updateUsername(String oldUsername,String newUsername){
        UserCredentials creds =credentialsStore.get(oldUsername);
        if (creds == null) return false;
        credentialsStore.remove(oldUsername);
        creds.username =newUsername;
        credentialsStore.put(newUsername, creds);
        return true;
    }

    // this will replaces the stored hashed password for user
    public static boolean updatePassword(String username, String newHashedPassword) {
        UserCredentials creds = credentialsStore.get(username);
        if(creds == null) return false;
        creds.hashedPassword = newHashedPassword;
        return true;
    }

    // it hashes plain-text password using SHA-256 (delegates to AccountValidation)
    public static String hashPassword(String plainText) {
        return AccountValidation.hashPassword(plainText);
    }
}
