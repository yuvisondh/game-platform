package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.network.ClientContext;
import ca.ucalgary.seng300.network.ClientData;
import ca.ucalgary.seng300.network.message.Payload.Error;
import ca.ucalgary.seng300.network.message.Payload.Profile.Req;
import ca.ucalgary.seng300.network.message.Payload.Profile.Res;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.account.stubs.UserCredentials;

public class ProfileHandler extends ServerHandler<Req, Res> {
    private final AccountDatabase accountDatabase;

    public ProfileHandler(AccountDatabase accountDatabase) { this.accountDatabase = accountDatabase; }

    @Override
    public Res handle(Req req) {
        return switch (req) {
            case Req.Get r -> getProfileHandler(r);
        };
    }

    public Res getProfileHandler(Req.Get req) {
        ClientData data = ClientContext.get();
        UserID userID = data.getPlayer().getID();
        if (userID == null) {
            return new Error("User not authenticated");
        }
        UserCredentials creds = accountDatabase.getData().getCredentialsStore().getCredentialsByUserID(userID);
        if (creds == null) {
            return new Error("User not found");
        }

        return new Res.Get(creds.profile);
    }
}
