package ca.ucalgary.seng300.network.handler.client;

import ca.ucalgary.seng300.network.message.Payload.Game.Res;

public class GameHandler implements ClientHandler<Res>{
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
    }

    private void handleMoveSync(Res.MoveSync moveSync) {
        // Another player made a move, we can update the game state now
    }

    private void handleError(Res.Error error) {
        // Something went wrong with our request, we can show an error message to the user
    }
}

