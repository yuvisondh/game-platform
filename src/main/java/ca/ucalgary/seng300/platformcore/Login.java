package ca.ucalgary.seng300.platformcore;

public class Login {

    // Tracks the current state of the login flow
    private LoginState state;

    // Stores the most recent error message from a failed login attempt
    private String lastError;

    // Stores the username of the currently logged-in user
    // This is null when nobody is logged in
    private String currentUsername;

    // Reference to the validation-side checker
    // Login uses this to ask if these credentials valid?
    private final credentialCheck credentialCheck;

    // Constructor: sets the initial values when a Login object is created
    public Login(credentialCheck credentialCheck) {
        // User starts off logged out
        this.state = LoginState.LOGGED_OUT;

        // No error yet at startup
        this.lastError = "";

        // No current user at startup
        this.currentUsername = null;

        // Save the validation/checking dependency
        this.credentialCheck = credentialCheck;
    }

    // Returns the current login state
    public LoginState getState() {
        return state;
    }

    // Returns the most recent login error message
    public String getLastError() {
        return lastError;
    }

    // Returns the username of the logged-in user, if there is one
    public String getCurrentUsername() {
        return currentUsername;
    }

    /** Main login method
     * Takes the username/password from UI and attempts to log in
     */
    public LoginResult userLoginCreds(String username, String password) {
        // As soon as a login attempt starts, mark it as pending
        state = LoginState.LOGIN_PENDING;

        // Clear any previous error before a new attempt
        lastError = "";

        // Basic null check so the method does not crash
        if (username == null || password == null) {
            // Login failed because required input is missing
            state = LoginState.LOGIN_FAILED;
            lastError = "Username and password cannot be null.";
            return new LoginResult(false, lastError);
        }

        // Basic empty/blank check
        if (username.isBlank() || password.isBlank()) {
            // Login failed because fields were empty
            state = LoginState.LOGIN_FAILED;
            lastError = "Username and password cannot be empty.";
            return new LoginResult(false, lastError);
        }

        // Ask the validation/checking layer whether the credentials are valid
        boolean isValid = credentialCheck.validateUser(username, password);

        if (isValid) {
            // If validation says success, update state to logged in
            state = LoginState.LOGGED_IN;

            // Save the username of the user who just logged in
            currentUsername = username;

            // Return a successful result to whoever called this method
            return new LoginResult(true, "Login successful.");
        } else {
            // If validation says failure, update state accordingly
            state = LoginState.LOGIN_FAILED;

            // No user should be stored as logged in
            currentUsername = null;

            // Save an error message for UI or debugging
            lastError = "Invalid username or password.";

            // Return a failed result to whoever called this method
            return new LoginResult(false, lastError);
        }
    }

    // Logs the current user out and resets login-related fields
    public void logout() {
        // Set state back to logged out
        state = LoginState.LOGGED_OUT;

        // Remove remembered username
        currentUsername = null;

        // Clear any old error
        lastError = "";
    }
}
