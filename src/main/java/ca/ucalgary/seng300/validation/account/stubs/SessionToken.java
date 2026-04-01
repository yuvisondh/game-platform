package ca.ucalgary.seng300.validation.account.stubs;

import java.io.Serializable;

import ca.ucalgary.seng300.Config;

public class SessionToken implements Serializable {
    public String tokenValue;
    public long createdAt;
    public String userID;

    public SessionToken(String tokenValue, String userID) {
        this.tokenValue = tokenValue;
        this.createdAt = System.currentTimeMillis();
        this.userID = userID;
    }
}
