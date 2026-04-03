package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.network.ClientData;
import ca.ucalgary.seng300.network.message.Payload.Error;
import ca.ucalgary.seng300.network.message.Payload.Profile.Req;
import ca.ucalgary.seng300.network.message.Payload.Profile.Res;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.PlayerStats;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.account.stubs.UserCredentials;

public class ProfileHandler extends ServerHandler<Req, Res> {
    private final AccountDatabase accountDatabase;
    private ClientData clientData;

    public ProfileHandler(AccountDatabase accountDatabase) { this.accountDatabase = accountDatabase; }

    @Override
    public Res handle(Req req, ClientData clientData) {
        this.clientData = clientData;
        return switch (req) {
            case Req.Get r      -> getProfileHandler(r);
            case Req.Stats r    -> getStatsHandler(r);
        };
    }

    public Res getProfileHandler(Req.Get req) {
        UserID userID = this.clientData.getPlayer().getID();
        UserCredentials creds = accountDatabase.getData().getCredentialsStore().getCredentialsByUserID(userID);
        if (creds == null) {
            return new Error("User not found");
        }

        return new Res.Get(creds.profile);
    }

    public Res getStatsHandler(Req.Stats req) {
        PlayerStats stats = this.clientData.getPlayer().getStats();
        return new Res.Stats(stats);
    }
}
