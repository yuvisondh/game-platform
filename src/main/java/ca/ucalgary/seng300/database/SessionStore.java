package ca.ucalgary.seng300.database;

import ca.ucalgary.seng300.Config;

/**
 * Client-side store for saved logins. Persists a {@link SessionAccounts} blob
 * (multiple user ids, tokens, display names, last active id) to
 * {@link Config#SESSION_ACCOUNTS_FILE}.
 * <p>
 * The account-picker UI is {@code views/accounts.html}; startup routing is in
 * {@link ca.ucalgary.seng300.MainApp} ({@code acc.size() > 1} loads that page,
 * {@code size() == 1} auto {@code loginWithToken}).
 */
public class SessionStore extends Database<SessionAccounts> {
    private SessionStore() {
        super(Config.SESSION_ACCOUNTS_FILE);
    }

    @Override
    protected SessionAccounts getDefaultData() {
        return new SessionAccounts();
    }
}
