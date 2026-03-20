package ca.ucalgary.seng300.validation.account;

import ca.ucalgary.seng300.validation.account.enums.AccountErrorCode;
import ca.ucalgary.seng300.validation.account.results.AccountValidationResult;
import ca.ucalgary.seng300.validation.account.results.ValidationResult;
import ca.ucalgary.seng300.validation.account.stubs.CredentialsStoreStub;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;
import ca.ucalgary.seng300.validation.account.stubs.TokenManager;
import ca.ucalgary.seng300.validation.account.stubs.UserCredentials;

public class AccountValidation {
    private CredentialsStoreStub credentialsStore;
    private TokenManager tokenStore;

    public AccountValidation(CredentialsStoreStub credentialsStore, TokenManager tokenStore) {
        this.credentialsStore = credentialsStore;
        this.tokenStore = tokenStore;
    }

    /**
     * Validates login attempt. On success: creates session token, stores it and returns it with the userProfile.
     *  and On failure: returns an appropriate error code.
     */

    public AccountValidationResult validateLogin(String username, String password) {

        // check format first
        if (!checkFormat(username, password)) {
            return new AccountValidationResult(false, AccountErrorCode.INVALID_FORMAT, "Username or password format is invalid.", null, null);
        }

        // look up user in credentials store
        UserCredentials creds = getUserCredentials(username);
        if (creds == null) {
            return new AccountValidationResult(false, AccountErrorCode.USER_NOT_FOUND, "No account found with that username.", null, null);
        }

        // Verify password matches stored hash
        if (!compareHashedPassword(password, creds.hashedPassword)) {
            return new AccountValidationResult(false, AccountErrorCode.INVALID_CREDENTIALS, "Incorrect password.", null, null);
        }

        // Issue session token and store it
        String tokenValue = generateSessionToken(creds.userID);
        tokenStore.writeToken(username, new SessionToken(tokenValue));

        return new AccountValidationResult(true, null,
                "Login successful.", creds.profile, tokenValue);
    }

   /**
    * Validates a registration request. checks format rules and username availability.
    * it does NOT create the account — AccountDatabaseManager does that after this returns success.
    */

    public ValidationResult validateRegistration(String username, String password) {

        //first format check
        if (!checkFormat(username, password)) {
            return new ValidationResult(false, AccountErrorCode.INVALID_FORMAT,
                    "Username must be 3–20 alphanumeric/underscore characters. "
                            + "Password must be 8–64 characters with at least one letter and one digit.");
        }

        // username availability
        if (!isUsernameAvailable(username)) {
            return new ValidationResult(false, AccountErrorCode.USERNAME_TAKEN,
                    "That username is already taken.");
        }

        return new ValidationResult(true, null, "Registration input is valid.");
    }

    public ValidationResult validateToken(String username, String token) {
        return null;
    }

    public ValidationResult endSessionToken(String username, String token) {
        return null;
    }

    public ValidationResult validateProfileEditUsername(String username, String password, String newUsername) {
        return null;
    }

    public ValidationResult validateProfileEditPassword(String username, String password, String newPassword) {
        return null;
    }

    private UserCredentials getUserCredentials(String username) {
        return null;
    }
    private boolean isUsernameAvailable(String username) {return true;}
    private boolean compareHashedPassword(String input, String storedHash) {return true;}
    private boolean checkFormat(String username, String password) {return true;}
    private String generateSessionToken(String userID) {return null;}
    private boolean isTokenExpired(SessionToken token) {return true;}
}
