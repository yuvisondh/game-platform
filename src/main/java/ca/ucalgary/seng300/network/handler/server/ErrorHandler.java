package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Error;
import ca.ucalgary.seng300.logger.Logging;

import java.util.logging.Logger;

public class ErrorHandler implements ServerHandler<Error, Error> {
    private static final Logger logger = Logging.getLogger("ErrorHandler");

    @Override
    public Error handle(Error payload) {
        logger.severe("Error received: " + payload.message());
        return new Error("Error received: " + payload.message());
    }
}


