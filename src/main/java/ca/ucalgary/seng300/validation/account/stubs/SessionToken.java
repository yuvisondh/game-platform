package ca.ucalgary.seng300.validation.account.stubs;

import java.io.Serializable;

public class SessionToken implements Serializable {
    public String tokenValue;
    public long createdAt;

    public SessionToken(String tokenValue) {
        this.tokenValue = tokenValue;
        this.createdAt = System.currentTimeMillis();
    }
}
