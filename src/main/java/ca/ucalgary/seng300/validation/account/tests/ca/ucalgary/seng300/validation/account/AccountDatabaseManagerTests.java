package ca.ucalgary.seng300.validation.account;
import ca.ucalgary.seng300.validation.account.enums.AccountErrorCode;
import ca.ucalgary.seng300.validation.account.results.AccountCreationResult;
import ca.ucalgary.seng300.validation.account.results.OperationResult;
import ca.ucalgary.seng300.validation.account.stubs.CredentialsStoreStub;
import ca.ucalgary.seng300.validation.account.stubs.TokenManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountDatabaseManagerTests {
    private AccountDatabaseManager manager;
    private CredentialsStoreStub credentialsStore;
    private TokenManager tokenManager;
    private AccountValidation validation;



}
