package ca.ucalgary.seng300.validation.account.stubs;

import java.io.Serializable;

import ca.ucalgary.seng300.validation.account.records.UserID;

public class UserProfile implements Serializable {
    public UserID userID;
    public String username;

    public UserProfile(UserID userID, String username) {
        this.userID = userID;
        this.username = username;
    }
}
