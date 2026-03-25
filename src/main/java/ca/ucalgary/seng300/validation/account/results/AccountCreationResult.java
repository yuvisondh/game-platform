package ca.ucalgary.seng300.validation.account.results;

import ca.ucalgary.seng300.validation.account.enums.AccountErrorCode;
import ca.ucalgary.seng300.validation.account.stubs.userProfile;

public class AccountCreationResult extends OperationResult {
    public String userID;
    public String token;
    public userProfile userProfile;

    private AccountCreationResult(boolean success, String message, AccountErrorCode errorCode,
                                  String token, userProfile userProfile) {
        super(success, message, errorCode);
        this.token= token;
        this.userProfile = userProfile;
        this.userID =(userProfile != null) ? userProfile.userID : null;
    }

    // its called on happy path: AccountCreationResult.success(token,profile)
    public static AccountCreationResult success(String token, userProfile profile) {
        return new AccountCreationResult(true, "Account created successfully.",
                null, token, profile);
    }

    // its called on failure: AccountCreationResult.failure(errorCode,message)
    public static AccountCreationResult failure(AccountErrorCode errorCode, String message) {
        return new AccountCreationResult(false, message, errorCode, null, null);
    }
}
