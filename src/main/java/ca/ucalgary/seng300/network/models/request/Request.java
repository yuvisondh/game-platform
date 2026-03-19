package ca.ucalgary.seng300.network.models.request;

import java.io.Serializable;

public abstract class Request implements Serializable {
    private RequestType type;

    public Request(RequestType type) {
        this.type = type;
    }

    public RequestType getType() {
        return type;
    }
}
