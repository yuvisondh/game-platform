package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Request;
import ca.ucalgary.seng300.network.message.Payload.Response;

public interface ServerHandler<Req extends Request, Res extends Response> {
    Res handle(Req payload);
}
