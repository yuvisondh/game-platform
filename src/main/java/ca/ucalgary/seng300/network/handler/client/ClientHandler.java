package ca.ucalgary.seng300.network.handler.client;

import ca.ucalgary.seng300.network.handler.Validatable;
import ca.ucalgary.seng300.network.message.Payload.Response;

public interface ClientHandler<Res extends Response> extends Validatable {
    void handle(Res serverResponse);
}
