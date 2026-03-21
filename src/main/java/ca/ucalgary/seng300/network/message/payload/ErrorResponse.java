package ca.ucalgary.seng300.network.message.payload;

import java.io.Serializable;

public record ErrorResponse(String errorMessage) implements Serializable {}
