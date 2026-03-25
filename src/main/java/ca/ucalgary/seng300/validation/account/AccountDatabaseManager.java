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
        userProfile profile = new userProfile(userID, username); // here i fixed lowercase u for userprofile.
        String hashedPassword = credentialsStore.hashPassword(password);
        UserCredentials credentials = new UserCredentials(userID, username, hashedPassword, profile);

        boolean credsSaved = credentialsStore.saveCredentials(credentials);
        if (!credsSaved) {
            return AccountCreationResult.failure(AccountErrorCode.SESSION_NOT_FOUND, "Database error!");
        }

        String token = validation.generateSessionToken(userID);
        tokenStore.writeToken(username, new SessionToken(token));

        return AccountCreationResult.success(token, profile);

    }

    public OperationResult updateUsername(String username, String password, String newUsername) {
        return null;
    }

    public OperationResult updatePassword(String username, String oldPassword, String newPassword) {
        return null;
    }

    public OperationResult deleteAccount(String username, String password) {
        return null;
    }
}
