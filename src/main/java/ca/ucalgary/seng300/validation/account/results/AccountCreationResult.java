package ca.ucalgary.seng300.validation.account.results;

import ca.ucalgary.seng300.validation.account.enums.AccountErrorCode;
import ca.ucalgary.seng300.validation.account.stubs.UserProfile;

public class AccountCreationResult extends OperationResult {
    public String token;
    public UserProfile userProfile;

    public AccountCreationResult(boolean success, String message, AccountErrorCode errorCode, String userID, String token, UserProfile userProfile) {
        super(success, message, errorCode);
        this.token = token;
        this.userProfile = userProfile;
    }

    public static AccountCreationResult success(String userID, String token, UserProfile userProfile) {
        return new AccountCreationResult(true, null, null, userID, token, userProfile);
    }

    public static AccountCreationResult failure(AccountErrorCode errorCode, String message) {
        return new AccountCreationResult(false, message, errorCode, null, null, null);
    }
}
