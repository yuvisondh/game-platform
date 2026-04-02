package ca.ucalgary.seng300.validation.account.stubs;

import ca.ucalgary.seng300.validation.account.records.UserID;


public class UserCredentials {
    public UserID userID;
    public String username;
    public String hashedPassword;
    public UserProfile profile;
    private long createdTime;
    private long lastValidationTime;

    public UserCredentials(UserID userID, String username, String hashedPassword, UserProfile profile) {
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
}
