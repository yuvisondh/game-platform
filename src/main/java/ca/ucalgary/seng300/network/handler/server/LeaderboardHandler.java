package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Leaderboard.Res;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.Leaderboard;
import ca.ucalgary.seng300.platformcore.LeaderboardExport;

import java.util.ArrayList;

import ca.ucalgary.seng300.database.LeaderboardDatabase;
import ca.ucalgary.seng300.network.ClientData;
import ca.ucalgary.seng300.network.message.Payload.Leaderboard.Req;

public class LeaderboardHandler extends ServerHandler<Req, Res> {
    private final LeaderboardDatabase leaderboardDatabase;

    public LeaderboardHandler(LeaderboardDatabase leaderboardDatabase) {
        this.leaderboardDatabase = leaderboardDatabase;
    }
    
    @Override
    public Res handle(Req req, ClientData clientData) {
        return switch (req) {
            case Req.Get r -> handleGetLeaderboard(r);
        };
    }

    public Res handleGetLeaderboard(Req.Get req) {
        GameType gameType = req.gameType();
        
        ArrayList<LeaderboardExport> entries = leaderboardDatabase.getData().getTopPlayers(-1, gameType);

        return new Res.Get(entries);
    }
}

