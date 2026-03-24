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
	    if (Objects.isNull(onMove)) throw new IllegalStateException("No callback for move");
	    onMove.accept(move);
    }

    private void handleMoveSync(Res.MoveSync moveSync) {
        // Another player made a move, we can update the game state now
        if (Objects.isNull(onMoveSync)) throw new IllegalStateException("No callback for move sync");
        onMoveSync.accept(moveSync);
    }

    private void handleError(Res.Error error) {
        // Something went wrong with our request, we can show an error message to the user
        if (Objects.isNull(onError)) throw new IllegalStateException("No callback for error");
        onError.accept(error);
    }

	@Override
	public void validate() {
	    Objects.requireNonNull(onMove,      "Move callback must be set");
	    Objects.requireNonNull(onMoveSync,  "Move sync callback must be set");
	    Objects.requireNonNull(onError,     "Error callback must be set");
	}
}

