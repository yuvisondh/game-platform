package main.java.ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload;
import main.java.ca.ucalgary.seng300.network.message.Payload.Game.Req;
import main.java.ca.ucalgary.seng300.network.message.Payload.Game.Res;
import main.java.ca.ucalgary.seng300.network.handler.server.ServerHandler;
import main.java.ca.ucalgary.seng300.platformcore.game.Game;

import java.util.function.Consumer;

public class GameHandler extends ServerHandler<Req, Res> {
    private String move;
    private boolean available;

    //assuming handle() only follows approveMove()
    @Override
    public Res handle(Req move) {
        if (move instanceof Req.Move) {
            this.move = move.move();
            if (!available) {
                available = true;
                return new Res.Move(); //showing move data received
            }
            else {
                return new Res.Error("Move data is sent too early");
            }
        }
        else {
            return new Res.Error("Unexpected request");
        }
    }

    public String getMove() { //expecting string of length 2 specifying the position of the cell only
        if (available) {
            available = false;
            return move;
        }
        else return "";
    }
    
}
