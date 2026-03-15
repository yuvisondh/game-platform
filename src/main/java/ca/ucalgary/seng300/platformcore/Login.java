package ca.ucalgary.seng300.platformcore;

public class Login {
    private LoginState state;
    private String lastError;
    private String currentUsername;
    private final CredentialCheck credentialCheck;

    public Login(CredentialCheck credentialCheck) {
        this.state = LoginState.LOGGED_OUT;
        this.lastError = "";
        this.currentUsername = null;
        this.credentialCheck = credentialCheck;
    }

    public LoginState getState() {
        return state;
    }

    public String getLastError() {
        return lastError;
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public LoginResult userLoginCreds(String username, String password) {
        state = LoginState.LOGIN_PENDING;
        lastError = "";

        // basic defensive checks
        if (username == null || password == null) {
            state = LoginState.LOGIN_FAILED;
            lastError = "Username and password cannot be null.";
            return new LoginResult(false, lastError);
        }

        if (username.isBlank() || password.isBlank()) {
            state = LoginState.LOGIN_FAILED;
            lastError = "Username and password cannot be empty.";
            return new LoginResult(false, lastError);
        }

        boolean isValid = credentialCheck.validateUser(username, password);

        if (isValid) {
            state = LoginState.LOGGED_IN;
            currentUsername = username;
            return new LoginResult(true, "Login successful.");
        } else {
            state = LoginState.LOGIN_FAILED;
            currentUsername = null;
            lastError = "Invalid username or password.";
            return new LoginResult(false, lastError);
        }
    }

    public void logout() {
        state = LoginState.LOGGED_OUT;
        currentUsername = null;
        lastError = "";
    }
}
