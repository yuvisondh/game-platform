package ca.ucalgary.seng300.validation.account;

import ca.ucalgary.seng300.validation.account.enums.AccountErrorCode;
import ca.ucalgary.seng300.validation.account.results.AccountCreationResult;
import ca.ucalgary.seng300.validation.account.results.OperationResult;
import ca.ucalgary.seng300.validation.account.results.ValidationResult;
import ca.ucalgary.seng300.validation.account.stubs.*;
import ca.ucalgary.seng300.validation.account.records.UserID;

import java.util.Random;

public class AccountDatabaseManager {
    /**
     * Creates an account using the given name and password.
     * Fails if username or password has invalid format or if username is taken
     * @param username A unique 3-20 character string
     * @param password A 8-64 character string with at least one letter and one digit
     * @return The results of the account creation process. If it fails, this will detail why.
     */
    public AccountCreationResult createAccount(String username, String password) {
        ValidationResult vr = AccountValidation.validateRegistration(username, password);
        if (!vr.isValid) {
            return AccountCreationResult.failure(vr.errorCode, vr.message);
        }
        UserID userID = new UserID(new Random().nextInt(Integer.MAX_VALUE));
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

    /**
     * Takes in the current username and password of a user and a new username. Changes the username to the new username
     * @param username Current username of the user
     * @param password Current password of the user (must be correct)
     * @param newUsername New username (A unique 3-20 character string)
     * @return The results of the account editing process. If it fails, this will detail why.
     */
    public OperationResult updateUsername(String username, String password, String newUsername) {
        ValidationResult vr = AccountValidation.validateProfileEditUsername(username, password, newUsername);
        if (!vr.isValid) {
            return AccountCreationResult.failure(vr.errorCode, vr.message);
        }
        UserCredentials credentials = CredentialsStoreStub.getCredentials(username);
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

    /**
     * Takes in the current username and password of a user and a new password. Changes the password to the new password
     * @param username Current username of the user
     * @param password Current password of the user (must be correct)
     * @param newPassword New password (8-64 character string with at least one letter and one digit)
     * @return The results of the account editing process. If it fails, this will detail why.
     */
    public OperationResult updatePassword(String username, String password, String newPassword) {
        ValidationResult vr = AccountValidation.validateProfileEditPassword(username, password, newPassword);
        if (!vr.isValid) {
            return OperationResult.failure(vr.message, vr.errorCode);
        }

        UserCredentials credentials = CredentialsStoreStub.getCredentials(username);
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

    /**
     * Takes in a username and password, and deletes the corresponding account
     * @param username Current Username
     * @param password Current password (must be correct)
     * @return The results of the account deletion process. If it fails, this will detail why.
     */
    public OperationResult deleteAccount(String username, String password) {
       UserCredentials credentials = CredentialsStoreStub.getCredentials(username);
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
