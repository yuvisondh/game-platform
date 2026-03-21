package ca.ucalgary.seng300.network.message;

import ca.ucalgary.seng300.network.handler.*;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class MessageRouter {
    private final Map<Class<?>, Handler<?, ?>> handlers = new HashMap<>();

    public void register(Handler<?, ?> handler) {
        Type generic = ((ParameterizedType) handler.getClass().getGenericInterfaces()[0]).getActualTypeArguments()[0];
        handlers.put((Class<?>) generic, handler);
    }

    @SuppressWarnings("unchecked")
    public Payload route(Payload payload) {
        Handler<Payload, Payload> handler = (Handler<Payload, Payload>) handlers.get(payload.getClass());
        if (handler == null) throw new IllegalArgumentException("No handler for: " + payload.getClass());
        return handler.handle(payload);
    }
}
