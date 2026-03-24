package ca.ucalgary.seng300.network.message;

import ca.ucalgary.seng300.network.handler.client.ClientHandler;
import ca.ucalgary.seng300.network.message.Payload.Request;
import ca.ucalgary.seng300.network.message.Payload.Response;

public class ClientRouter extends AbstractRouter<ClientHandler<?>> {
    @Override
    public void register(ClientHandler<?> handler) {
        handler.validate();
        super.register(handler);
    }
    
    @SuppressWarnings("unchecked")
    public void route(Response res) {
        ClientHandler<Response> h = (ClientHandler<Response>) resolveUnknown(res.getClass());
        if (h == null) throw new IllegalStateException("No handler: " + res.getClass());
        h.handle(res);
    }
}

