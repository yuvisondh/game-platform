package ca.ucalgary.seng300.network.message;

import ca.ucalgary.seng300.logger.Logging;
import ca.ucalgary.seng300.network.handler.server.Handler;
import ca.ucalgary.seng300.network.message.Payload.Request;
import ca.ucalgary.seng300.network.message.Payload.Response;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.logging.Logger;
import java.util.HashMap;
import java.util.Map;

public class MessageRouter {
    private final Map<Class<?>, Handler<?, ?>> handlers = new HashMap<>();
    private final static Logger logger = Logging.getLogger("MessageRouter");

    public void register(Handler<?, ?> handler) {
        Type generic = ((ParameterizedType) handler.getClass().getGenericInterfaces()[0]).getActualTypeArguments()[0];
        handlers.put((Class<?>) generic, handler);
    }

    private Handler<?, ?> resolveUnknown(Class<?> payloadType) {
        if (payloadType == null) return null;
        logger.info("Superclass of payload type: " + payloadType.getName() + " is " + payloadType.getSuperclass().getName());
        for (Class<?> iface : payloadType.getInterfaces()) {
            Handler<?, ?> h = handlers.get(iface);
            if (h != null) return h;
        }
        return resolveUnknown(payloadType.getSuperclass());
    }

    @SuppressWarnings("unchecked")
    public Response route(Request payload) {
        Class<?> payloadClass = payload.getClass();
        Handler<Request, Response> handler = (Handler<Request, Response>) handlers.get(payload.getClass());
        if (handler == null) {
            logger.warning("No handler found for payload type: " + payloadClass.getName() + ", attempting to resolve unknown handler...");
            handler = (Handler<Request, Response>) this.resolveUnknown(payloadClass);
            if (handler == null) {
                throw new IllegalStateException("No handler found for payload type: " + payloadClass.getName());
            }
            // Cache the handler for this payload
            handlers.put(payloadClass, handler);
        }
        return handler.handle(payload);
    }
}
