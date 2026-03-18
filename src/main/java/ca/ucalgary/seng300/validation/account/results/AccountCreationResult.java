package ca.ucalgary.seng300.validation.account.results;

import ca.ucalgary.seng300.validation.account.enums.AccountErrorCode;

public class AccountCreationResult extends OperationResult {
    public String userID;
    public String token;
    public AccountCreationResult(boolean success, String message, AccountErrorCode errorCode) {
        super(success, message, errorCode);
        this.userID = userID;
        this.token = token;
    }
}
