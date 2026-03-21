package ca.ucalgary.seng300.network.handler;

import ca.ucalgary.seng300.network.message.Payload;
import ca.ucalgary.seng300.logger.Logging;

import java.util.logging.Logger;

public class ErrorHandler {
    private static final Logger logger = Logging.getLogger("ErrorHandler");
    public static Payload handle(Payload.Error payload) {
        logger.severe("Error received: " + payload.message());
        return new Payload.Error("Error received: " + payload.message());
    }
}


