package ca.ucalgary.seng300.network.message.payload;

import java.io.Serializable;

public record JoinLobbyRequest(String lobbyId, String joinCode) implements Serializable {}
