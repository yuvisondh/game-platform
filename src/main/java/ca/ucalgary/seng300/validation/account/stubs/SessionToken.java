package ca.ucalgary.seng300.validation.account.stubs;

public class SessionToken {
    public String tokenValue;
    public long createdAt;

    public SessionToken(String tokenValue) {

        this.tokenValue = tokenValue;
        this.createdAt = System.currentTimeMillis();
    }
}
