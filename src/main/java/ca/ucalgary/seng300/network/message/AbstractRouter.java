package ca.ucalgary.seng300.network.message;

import ca.ucalgary.seng300.logger.Logging;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.logging.Logger;
import java.util.HashMap;
import java.util.Map;

public abstract class AbstractRouter<H>{
    // Payload type to handler mapping.
    protected final Map<Class<?>, H> handlers = new HashMap<>();

    // Handler class to handler instance mapping.
    protected final Map<Class<?>, H> handlerInstances = new HashMap<>();
    
    protected final static Logger logger = Logging.getLogger("MessageRouter");

    public void register(H handler) {
        Type generic = ((ParameterizedType) handler
                            .getClass()
                            .getGenericSuperclass())
                            .getActualTypeArguments()[0];
        handlers.put((Class<?>) generic, handler);
        handlerInstances.put(handler.getClass(), handler);
    }

    protected H resolveUnknown(Class<?> payloadType) {
        if (payloadType == null) return null;
        logger.info("Superclass of payload type: " + payloadType.getName() + " is " + payloadType.getSuperclass().getName());
        H handler = handlers.get(payloadType);
        if (handler != null) return handler;
        for (Class<?> iface : payloadType.getInterfaces()) {
            handler = handlers.get(iface);
            if (handler != null) {
                // Cache the handler for this payload type for future lookups
                handlers.put(payloadType, handler);
                return handler;
            }
        }
        return resolveUnknown(payloadType.getSuperclass());
    }

    @SuppressWarnings("unchecked")
    public <E extends H> E getHandler(Class<?> type) { 
        return (E) handlerInstances.get(type);
    }
}

