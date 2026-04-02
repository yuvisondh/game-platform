package ca.ucalgary.seng300.validation.account;

import ca.ucalgary.seng300.validation.account.enums.AccountErrorCode;
import ca.ucalgary.seng300.validation.account.results.AccountCreationResult;
import ca.ucalgary.seng300.validation.account.results.OperationResult;
import ca.ucalgary.seng300.validation.account.results.ValidationResult;
import ca.ucalgary.seng300.validation.account.stubs.*;

import java.util.UUID;

public class AccountDatabaseManager {
    public AccountCreationResult createAccount(String username, String password) {
        ValidationResult vr = AccountValidation.validateRegistration(username, password);
        if (!vr.isValid) {
            return AccountCreationResult.failure(vr.errorCode, vr.message);
        }
        String userID = UUID.randomUUID().toString();
        UserProfile profile = new UserProfile(userID, username); // here i fixed lowercase u for userprofile.
        String hashedPassword = CredentialsStoreStub.hashPassword(password);
        UserCredentials credentials = new UserCredentials(userID, username, hashedPassword, profile);

        boolean credsSaved = CredentialsStoreStub.saveCredentials(credentials);
        if (!credsSaved) {
            return AccountCreationResult.failure(AccountErrorCode.SESSION_NOT_FOUND, "Database error!");
        }

        String token = AccountValidation.generateSessionToken(userID);
        TokenManager.writeToken(username, new SessionToken(token));

        return AccountCreationResult.success(userID, token, profile);

    }

    public OperationResult updateUsername(String username, String password, String newUsername) {
        ValidationResult vr = AccountValidation.validateProfileEditUsername(username, password, newUsername);
        if (!vr.isValid) {
            return AccountCreationResult.failure(vr.errorCode, vr.message);
        }
        UserCredentials credentials = AccountValidation.getUserCredentials(username);
        UserCredentials updatedCreds = new UserCredentials(
                credentials.userID,
                newUsername,
                credentials.hashedPassword,
                new UserProfile(credentials.userID, newUsername)
        );
        CredentialsStoreStub.deleteCredentials(username);
        CredentialsStoreStub.saveCredentials(updatedCreds);
        return OperationResult.success();
    }

    public OperationResult updatePassword(String username, String oldPassword, String newPassword) {
        ValidationResult vr = AccountValidation.validateProfileEditPassword(username, oldPassword, newPassword);
        if (!vr.isValid) {
            return OperationResult.failure(vr.message, vr.errorCode);
        }

        UserCredentials credentials = AccountValidation.getUserCredentials(username);
        String newHashedPassword = AccountValidation.hashPassword(newPassword);
        UserCredentials updatedCreds = new UserCredentials(
                credentials.userID,
                credentials.username,
                newHashedPassword,
                credentials.profile
        );
        CredentialsStoreStub.updatePassword(username, newHashedPassword);
        return OperationResult.success();
    }

    public OperationResult deleteAccount(String username, String password) {
       UserCredentials credentials = AccountValidation.getUserCredentials(username);
       if (credentials == null) {
           return OperationResult.failure("User not found", AccountErrorCode.USER_NOT_FOUND);
       }
       if (password == null || !AccountValidation.hashPassword(password).equals(credentials.hashedPassword)) {
           return OperationResult.failure("Wrong password", AccountErrorCode.INVALID_CREDENTIALS);
       }
       CredentialsStoreStub.deleteCredentials(username);
       TokenManager.removeToken(username);
       return OperationResult.success();
    }
}
