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

}
