package ca.ucalgary.seng300.network.message.payload;

import java.io.Serializable;

public record LoginResponse(String sessionId) implements Serializable {}
