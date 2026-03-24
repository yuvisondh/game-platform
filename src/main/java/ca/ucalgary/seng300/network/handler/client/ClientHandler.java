package ca.ucalgary.seng300.network.handler.client;

import ca.ucalgary.seng300.network.message.Payload.Response;

public interface ClientHandler<Res extends Response> {
    void handle(Res serverResponse);
}

