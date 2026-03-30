package ca.ucalgary.seng300.validation.account.stubs;

public class UserCredentials {
    public UserProfile profile;
    public String hashedPassword;
    private long createdTime;
    private long lastValidationTime;

    public UserCredentials(UserProfile profile, String hashedPassword) {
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
}
