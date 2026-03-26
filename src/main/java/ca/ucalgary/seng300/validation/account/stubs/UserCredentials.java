package ca.ucalgary.seng300.validation.account.stubs;

public class UserCredentials {
    public String userID;
    public String username;
    public String hashedPassword;
    public UserProfile profile;
    private long createdTime;
    private long lastValidationTime;

    public UserCredentials(String userID, String username, String hashedPassword, UserProfile profile) {
        this.userID = userID;
        this.username = username;
        this.hashedPassword = hashedPassword;
        this.profile = profile;
        this.createdTime = System.currentTimeMillis();
        this.lastValidationTime = System.currentTimeMillis();
    }

    public long getCreatedTime() {
        return createdTime;
    }

    public long getLastValidationTime() {
        return lastValidationTime;
    }

    private void updateValidationTime() {
        this.lastValidationTime = System.currentTimeMillis();
    }
}
