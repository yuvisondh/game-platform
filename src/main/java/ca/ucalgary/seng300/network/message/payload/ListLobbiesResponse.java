package ca.ucalgary.seng300.network.message.payload;

import java.io.Serializable;
import java.util.ArrayList;

import ca.ucalgary.seng300.platformcore.Lobby;

public record ListLobbiesResponse(ArrayList<Lobby> lobbies) implements Serializable {}
