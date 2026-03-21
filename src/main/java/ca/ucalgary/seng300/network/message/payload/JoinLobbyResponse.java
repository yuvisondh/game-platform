package ca.ucalgary.seng300.network.message.payload;

import java.io.Serializable;

import ca.ucalgary.seng300.platformcore.Lobby;

public record JoinLobbyResponse(Lobby lobby) implements Serializable {}
