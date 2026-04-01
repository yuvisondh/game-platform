package ca.ucalgary.seng300.validation.account.stubs;

import java.io.Serializable;

public class UserProfile implements Serializable {
    public String userID;
    public String username;

    public UserProfile(String userID, String username) {
        this.userID = userID;
        this.username = username;
    }
}
