package ca.ucalgary.seng300.network.handler.client;

import java.util.Objects;
import java.util.function.Consumer;

import ca.ucalgary.seng300.network.message.Payload.Matchmaking.Req;
import ca.ucalgary.seng300.network.message.Payload.Matchmaking.Res;
import ca.ucalgary.seng300.platformcore.GameType;

public class MatchmakingHandler extends ClientHandler<Res> {
    private Consumer<Res.Queued> onQueued;
    private Consumer<Res.Matched> onMatched;
    private Consumer<Res.Left> onLeft;
    private Consumer<Res.Error> onError;

    public void setOnQueued(Consumer<Res.Queued> cb) { this.onQueued = cb; }
    public void setOnMatched(Consumer<Res.Matched> cb) { this.onMatched = cb; }
    public void setOnLeft(Consumer<Res.Left> cb) { this.onLeft = cb; }
    public void setOnError(Consumer<Res.Error> cb) { this.onError = cb; }

    @Override
    public void handle(Res serverResponse) {
        switch (serverResponse) {
            case Res.Queued r -> onQueued.accept(r);
            case Res.Matched r -> onMatched.accept(r);
            case Res.Left r -> onLeft.accept(r);
            case Res.Error e -> onError.accept(e);
        }
    }

    public void joinQueue(GameType gameType) {
        this.sender.accept(new Req.Join(gameType));
    }

    public void leaveQueue(GameType gameType) {
        this.sender.accept(new Req.Leave(gameType));
    }

    @Override
    public void validate() {
        Objects.requireNonNull(onQueued, "MatchmakingHandler: onQueued not set");
        Objects.requireNonNull(onMatched, "MatchmakingHandler: onMatched not set");
        Objects.requireNonNull(onLeft, "MatchmakingHandler: onLeft not set");
        Objects.requireNonNull(onError, "MatchmakingHandler: onError not set");
    }
}