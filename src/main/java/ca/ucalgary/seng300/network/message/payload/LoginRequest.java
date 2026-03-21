package ca.ucalgary.seng300.network.message.payload;

import java.io.Serializable;

public record LoginRequest(String username, String password) implements Serializable {}
