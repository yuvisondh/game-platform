package ca.ucalgary.seng300.validation.account;

import ca.ucalgary.seng300.validation.account.enums.AccountErrorCode;
import ca.ucalgary.seng300.validation.account.results.AccountCreationResult;
import ca.ucalgary.seng300.validation.account.results.OperationResult;
import ca.ucalgary.seng300.validation.account.results.ValidationResult;
import ca.ucalgary.seng300.validation.account.stubs.*;

import java.util.UUID;

public class AccountDatabaseManager {
    private CredentialsStoreStub credentialsStore;
    private TokenManager tokenStore;
    private AccountValidation validation;

    public AccountDatabaseManager(CredentialsStoreStub credentialsStore, TokenManager tokenStore, AccountValidation validation) {
        this.credentialsStore = credentialsStore;
        this.tokenStore = tokenStore;
        this.validation = validation;
    }

    public AccountCreationResult createAccount(String username, String password) {
        ValidationResult vr = validation.validateRegistration(username, password);
        if (!vr.isValid) {
            return AccountCreationResult.failure(vr.errorCode, vr.message);
        }
        String userID = UUID.randomUUID().toString();
        UserProfile profile = new UserProfile(userID, username); // here i fixed lowercase u for userprofile.
        String hashedPassword = credentialsStore.hashPassword(password);
        UserCredentials credentials = new UserCredentials(userID, username, hashedPassword, profile);

        boolean credsSaved = credentialsStore.saveCredentials(credentials);
        if (!credsSaved) {
            return AccountCreationResult.failure(AccountErrorCode.SESSION_NOT_FOUND, "Database error!");
        }

        String token = validation.generateSessionToken(userID);
        tokenStore.writeToken(username, new SessionToken(token));

        return AccountCreationResult.success(userID, token, profile);

    }

    public OperationResult updateUsername(String username, String password, String newUsername) {
        ValidationResult vr = validation.validateProfileEditUsername(username, password, newUsername);
        if (!vr.isValid) {
            return AccountCreationResult.failure(vr.errorCode, vr.message);
        }
        UserCredentials credentials = validation.getUserCredentials(username);
        UserCredentials updatedCreds = new UserCredentials(
                credentials.userID,
                newUsername,
                credentials.hashedPassword,
                new UserProfile(credentials.userID, newUsername)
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
        String newHashedPassword = validation.hashPassword(newPassword);
        UserCredentials updatedCreds = new UserCredentials(
                credentials.userID,
                credentials.username,
                newHashedPassword,
                credentials.profile
        );
        credentialsStore.updatePassword(username, newHashedPassword);
        return OperationResult.success();
    }

    public OperationResult deleteAccount(String username, String password) {
       UserCredentials credentials = validation.getUserCredentials(username);
       if (credentials == null) {
           return OperationResult.failure("User not found", AccountErrorCode.USER_NOT_FOUND);
       }
       if (password == null || !validation.hashPassword(password).equals(credentials.hashedPassword)) {
           return OperationResult.failure("Wrong password", AccountErrorCode.INVALID_CREDENTIALS);
       }
       credentialsStore.deleteCredentials(username);
       tokenStore.removeToken(username);
       return OperationResult.success();
    }
}
