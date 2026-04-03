package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Game.Res;
import ca.ucalgary.seng300.network.ClientData;
import ca.ucalgary.seng300.network.message.Payload.Game.Req;

public class GameHandler extends ServerHandler<Req, Res> {
    public GameHandler() {
    }
    
    @Override
    public Res handle(Req req, ClientData clientData) {
        return switch (req) {
            case Req.Move r -> handleMove(r);
        };
    }

    public Res handleMove(Req.Move req) {
        // TODO: Implement game logic here
        return null;
    }
}
