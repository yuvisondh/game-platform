package ca.ucalgary.seng300.network.message;

import java.io.Serializable;

public class Message implements Serializable {
    private final Payload payload;

    public Message(Payload payload) {
        this.payload = payload;
    }

    public Payload getPayload() {
        return payload;
    }
}
