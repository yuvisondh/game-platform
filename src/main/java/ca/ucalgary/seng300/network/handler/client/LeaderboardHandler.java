package ca.ucalgary.seng300.network.handler.client;

import ca.ucalgary.seng300.network.message.Payload;

import java.util.Objects;
import java.util.function.Consumer;

public class LeaderboardHandler extends ClientHandler<Payload.Leaderboard.Res> {
    private Consumer<Payload.Leaderboard.Res.Get> onGetLeaderboard;
    private Consumer<Payload.Leaderboard.Res.Error> onError;

    public void setOnGetLeaderboard(Consumer<Payload.Leaderboard.Res.Get> cb)     { this.onGetLeaderboard = cb; }

    public void setOnError(Consumer<Payload.Leaderboard.Res.Error> cb)        { this.onError = cb; }

    @Override
    public void handle(Payload.Leaderboard.Res serverResponse) {
        switch (serverResponse) {
            case Payload.Leaderboard.Res.Get r  -> onGetLeaderboard.accept(r);
            case Payload.Leaderboard.Res.Error e    -> onError.accept(e);
        }
    }

    public void getLeaderboard(Consumer<Payload.Leaderboard.Res.Get> onGetLeaderboard){
        this.sender.accept(new Payload.Leaderboard.Req.Get());
    }

    @Override
    public void validate() {
        Objects.requireNonNull(onGetLeaderboard, "Get Leaderboard callback must be set");
    }
}