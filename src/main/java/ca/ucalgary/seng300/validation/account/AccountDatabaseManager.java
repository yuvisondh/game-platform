package ca.ucalgary.seng300.validation.account;

import ca.ucalgary.seng300.validation.account.results.AccountCreationResult;
import ca.ucalgary.seng300.validation.account.results.OperationResult;
import ca.ucalgary.seng300.validation.account.stubs.CredentialsStoreStub;
import ca.ucalgary.seng300.validation.account.stubs.TokenManager;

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
        return null;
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
