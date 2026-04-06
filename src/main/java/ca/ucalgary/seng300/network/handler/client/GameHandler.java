package ca.ucalgary.seng300.network.handler.client;

import java.util.Objects;
import java.util.function.Consumer;

import ca.ucalgary.seng300.network.message.Payload.Game.Res;
import ca.ucalgary.seng300.network.message.Payload.Game.Req;
import ca.ucalgary.seng300.network.message.Payload.Compound;
import ca.ucalgary.seng300.platformcore.game.GameMove;

public class GameHandler extends ClientHandler<Res>{
    private Consumer<Res.Move>     onMove;
    private Consumer<Res.Error>    onError;

    public void setOnMove       (Consumer<Res.Move> cb)         { this.onMove = cb; }
    public void setOnError      (Consumer<Res.Error> cb)        { this.onError = cb; }
    
	@Override
	public void handle(Res serverResponse) {
		switch (serverResponse) {
            case Res.Move r     -> onMove.accept(r);
            case Res.Error e    -> onError.accept(e);
            case Res.Compound x -> throw new IllegalStateException("Compound must unpacked by server");
        }
	}

	public void playMove(GameMove move) {
        this.sender.accept(new Req.Move(move));
    }

	@Override
	public void validate() {
	    Objects.requireNonNull(onMove,      "Move callback must be set");
	    Objects.requireNonNull(onError,     "Error callback must be set");
	}
}

