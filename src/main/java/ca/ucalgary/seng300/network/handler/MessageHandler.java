package ca.ucalgary.seng300.network.handler;

import ca.ucalgary.seng300.network.message.Payload;
import ca.ucalgary.seng300.network.message.Message;

public interface MessageHandler<P extends Payload> {
    public Message handle(P payload);
}
