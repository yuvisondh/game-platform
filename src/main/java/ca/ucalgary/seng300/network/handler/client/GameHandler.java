package ca.ucalgary.seng300.network.handler.client;

import java.util.Objects;
import java.util.function.Consumer;

import ca.ucalgary.seng300.network.message.Payload.Game.Res;

public class GameHandler implements ClientHandler<Res>{
    private Consumer<Res.Move>     onMove;
    private Consumer<Res.MoveSync> onMoveSync;
    private Consumer<Res.Error>    onError;

    public void setOnMove       (Consumer<Res.Move> cb)         { this.onMove = cb; }
    public void setOnMoveSync   (Consumer<Res.MoveSync> cb)     { this.onMoveSync = cb; }
    public void setOnError      (Consumer<Res.Error> cb)        { this.onError = cb; }
    
	@Override
	public void handle(Res serverResponse) {
		switch (serverResponse) {
            case Res.Move r     -> handleMove(r);
            case Res.MoveSync r -> handleMoveSync(r);
            case Res.Error e    -> handleError(e);
        }
	}

	private void handleMove(Res.Move move) {
	    // Our request success, we can update the game state now
	    onMove.accept(move);
    }

    private void handleMoveSync(Res.MoveSync moveSync) {
        // Another player made a move, we can update the game state now
        onMoveSync.accept(moveSync);
    }

    private void handleError(Res.Error error) {
        // Something went wrong with our request, we can show an error message to the user
        onError.accept(error);
    }

	@Override
	public void validate() {
	    Objects.requireNonNull(onMove,      "onMove callback must be set");
	    Objects.requireNonNull(onMoveSync,  "onMoveSync callback must be set");
        Objects.requireNonNull(onError,     "onError callback must be set");
	}
}

