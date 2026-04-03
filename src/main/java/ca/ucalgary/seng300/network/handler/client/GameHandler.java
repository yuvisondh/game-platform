package ca.ucalgary.seng300.network.handler.client;

import java.util.Objects;
import java.util.function.Consumer;

import ca.ucalgary.seng300.network.message.Payload.Game.Res;
import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.network.message.Payload.Game.Req;

public class GameHandler extends ClientHandler<Res>{
    private Consumer<Res.Move>     onMove;
    private Consumer<Res.MoveSync> onMoveSync;
    private Consumer<Res.Error>    onError;

    public void setOnMove       (Consumer<Res.Move> cb)         { this.onMove = cb; }
    public void setOnMoveSync   (Consumer<Res.MoveSync> cb)     { this.onMoveSync = cb; }
    public void setOnError      (Consumer<Res.Error> cb)        { this.onError = cb; }
    
	@Override
	public void handle(Res serverResponse) {
		switch (serverResponse) {
            case Res.Move r     -> onMove.accept(r);
            case Res.MoveSync r -> onMoveSync.accept(r);
            case Res.Error e    -> onError.accept(e);
        }
	}

	public void playMove(GameMove move) {
        this.sender.accept(new Req.Move(move));
    }

	@Override
	public void validate() {
	    Objects.requireNonNull(onMove,      "Move callback must be set");
	    Objects.requireNonNull(onMoveSync,  "Move sync callback must be set");
	    Objects.requireNonNull(onError,     "Error callback must be set");
	}
}

