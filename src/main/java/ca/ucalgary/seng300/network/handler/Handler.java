package ca.ucalgary.seng300.network.handler;

import ca.ucalgary.seng300.network.message.Payload;

public interface Handler<Req extends Payload, Res extends Payload> {
    Res handle(Req payload);
}
