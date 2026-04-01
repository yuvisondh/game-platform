package ca.ucalgary.seng300.validation.account;

import ca.ucalgary.seng300.validation.account.enums.AccountErrorCode;
import ca.ucalgary.seng300.validation.account.results.AccountCreationResult;
import ca.ucalgary.seng300.validation.account.results.OperationResult;
import ca.ucalgary.seng300.validation.account.results.ValidationResult;
import ca.ucalgary.seng300.validation.account.stubs.*;

import java.io.Serializable;
import java.util.UUID;

public class AccountDatabaseManager implements Serializable {
    private CredentialsStoreStub credentialsStore;
    private TokenManager tokenStore;
    private AccountValidation validation;

    public AccountDatabaseManager(AccountValidation validation) {
        this.validation = validation;
        this.credentialsStore = validation.getCredentialsStore();
        this.tokenStore = validation.getTokenStore();
    }

    public UserCredentials getUserCredentials(String username) {
        return credentialsStore.getCredentials(username);
    }

    public TokenManager getTokenManager() {
        return tokenStore;
    }

    public AccountValidation getAccountValidation() {
        return validation;
    }

    
    public SessionToken getSessionToken(String userID) {
        SessionToken token = tokenStore.getToken(userID);
        ValidationResult result = validation.validateToken(token);
        if (result.isValid) {
            SessionToken newToken = validation.generateSessionToken(validation.getUserCredentials(userID).profile.userID);
            tokenStore.writeToken(userID, newToken);
            return newToken;
        }
        return tokenStore.getToken(userID);
    }

    public boolean validateAuth(String username, String password) {
        UserCredentials credentials = credentialsStore.getCredentials(username);
        if (credentials == null) {
            return false;
        }
        String hashedPassword = AccountValidation.hashPassword(password);
        return hashedPassword.equals(credentials.hashedPassword);
    }
    
    public AccountCreationResult createAccount(String username, String password) {
        ValidationResult vr = validation.validateRegistration(username, password);
        if (!vr.isValid) {
            return AccountCreationResult.failure(vr.errorCode, vr.message);
        }
        String userID = UUID.randomUUID().toString();
        UserProfile profile = new UserProfile(userID, username); // here i fixed lowercase u for userprofile.
        String hashedPassword = credentialsStore.hashPassword(password);
        UserCredentials credentials = new UserCredentials(profile, hashedPassword);

        boolean credsSaved = credentialsStore.saveCredentials(credentials);
        if (!credsSaved) {
            return AccountCreationResult.failure(AccountErrorCode.SESSION_NOT_FOUND, "Database error!");
        }

        SessionToken token = validation.generateSessionToken(userID);
        tokenStore.writeToken(username, token);

        return AccountCreationResult.success(userID, token, profile);

    }

    public OperationResult updateUsername(String username, String password, String newUsername) {
        ValidationResult vr = validation.validateProfileEditUsername(username, password, newUsername);
        if (!vr.isValid) {
            return AccountCreationResult.failure(vr.errorCode, vr.message);
        }
        UserCredentials credentials = validation.getUserCredentials(username);
        UserCredentials updatedCreds = new UserCredentials(
                new UserProfile(credentials.profile.userID, newUsername),
                credentials.hashedPassword
        );
        credentialsStore.deleteCredentials(username);
        credentialsStore.saveCredentials(updatedCreds);
        return OperationResult.success();
    }

    public OperationResult updatePassword(String username, String oldPassword, String newPassword) {
        ValidationResult vr = validation.validateProfileEditPassword(username, oldPassword, newPassword);
        if (!vr.isValid) {
            return OperationResult.failure(vr.message, vr.errorCode);
        }

        UserCredentials credentials = validation.getUserCredentials(username);
        String newHashedPassword = AccountValidation.hashPassword(newPassword);
        UserCredentials updatedCreds = new UserCredentials(
                credentials.profile,
                newHashedPassword
        );
        credentialsStore.updatePassword(username, newHashedPassword);
        return OperationResult.success();
    }

    public OperationResult deleteAccount(String username, String password) {
       UserCredentials credentials = validation.getUserCredentials(username);
       if (credentials == null) {
           return OperationResult.failure("User not found", AccountErrorCode.USER_NOT_FOUND);
       }
       if (password == null || !AccountValidation.hashPassword(password).equals(credentials.hashedPassword)) {
           return OperationResult.failure("Wrong password", AccountErrorCode.INVALID_CREDENTIALS);
       }
       credentialsStore.deleteCredentials(username);
       tokenStore.removeToken(username);
       return OperationResult.success();
    }
}
