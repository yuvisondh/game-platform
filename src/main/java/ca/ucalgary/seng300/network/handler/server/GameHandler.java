package main.java.ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload;
import main.java.ca.ucalgary.seng300.network.message.Payload.Game.Req;
import main.java.ca.ucalgary.seng300.network.message.Payload.Game.Res;
import main.java.ca.ucalgary.seng300.network.handler.server.ServerHandler;

import java.util.function.Consumer;

public class GameHandler extends ServerHandler<Req, Res> {
    private Consumer<Req.Move>     fromMove; //not expecting any other kind of requests
    private Consumer<Res.Move>     onMove;
    private Consumer<Res.Error>    onError; //not going to send any other kind of response
    private boolean approved = false;

    //assuming handle() only follows approveMove()
    @Override
    public void handle(Req move) {
        if (move instanceof Req.Move) {
            fromMove.accept(move);
            if (approved) {
                onMove.accept(new Res.Move());
            }
            else {
                onError.accept(new Res.Error("Move rejected"));
            }
        }
        else {
            onError.accept(new Res.Error("Unexpected request"));
        }
    }

    public boolean approveMove(String move) {
        approved = true;
    }

    public boolean disapproveMove(String move) {
        approved = false;
    }
    
}
