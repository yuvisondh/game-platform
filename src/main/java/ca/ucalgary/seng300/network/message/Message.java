package ca.ucalgary.seng300.network.message;

import java.io.Serializable;

public class Message implements Serializable {
    private final MessageType type;
    private final Serializable payload;

    public Message(MessageType type, Serializable payload) {
        this.type = type;
        this.payload = payload;
    }

    public MessageType getType() {
        return this.type;
    }

    public <T extends Serializable> T getPayload(Class<T> payloadCls) {
        return payloadCls.cast(this.payload);
    }
}
