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

    @BeforeEach
    void setup() {
        credentialsStore = new CredentialsStoreStub();
        tokenManager = new TokenManager();
        validation = new AccountValidation(credentialsStore, tokenManager);
        manager = new AccountDatabaseManager(credentialsStore, tokenManager, validation);
    }

    //CreateAccount tests

    @Test
    void createAccountValidInputShouldSucceed() {
        AccountCreationResult result = manager.createAccount("Ronin", "123456");
        assertTrue(result.success);
        assertNotNull(result.token);
        assertNotNull(result.userProfile);
    }



}
