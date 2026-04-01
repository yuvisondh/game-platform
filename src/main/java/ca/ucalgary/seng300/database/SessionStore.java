package ca.ucalgary.seng300.database;

import ca.ucalgary.seng300.Config;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;

public class SessionStore extends Database<SessionToken> {
    private SessionStore() { super(Config.SESSION_FILE); }

	@Override
	protected SessionToken getDefaultData() {
	    // Just placeholder invalid token
	    return new SessionToken("", new UserID(""));
	}
}

