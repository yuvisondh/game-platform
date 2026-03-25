package ca.ucalgary.seng300.network;

import java.io.ObjectOutputStream;

import ca.ucalgary.seng300.platformcore.Player;

public class ClientData {
    private ObjectOutputStream out;
    private Player player;

    public ClientData(ObjectOutputStream out) {
        this.out = out;
    }

    public ObjectOutputStream getOutStream() {
        return this.out;
    }

    public Player getPlayer() {
        return this.player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    @Override
    public int hashCode() {
        return this.player.getID().hashCode();
    }
}
