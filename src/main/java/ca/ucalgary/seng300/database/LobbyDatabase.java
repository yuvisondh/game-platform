package ca.ucalgary.seng300.database;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.Lobby;

import java.util.ArrayList;
import java.util.HashMap;

public class LobbyDatabase {
  public static HashMap<String, Lobby> lobbies = new HashMap<>(); //all lobbies
  public static HashMap<String, Lobby> C4Lobbies = new HashMap<>(); //all connect four lobbies
  public static HashMap<String, Lobby> TTTLobbies = new HashMap<>(); //all tic tac toe lobbies
  public static ArrayList<String> usedJoinCodes = new ArrayList<>(); //list of used join codes to prevent duplicates

  public static void createLobby(Lobby lobby) {
    lobbies.put(lobby.getID(), lobby);
    if (lobby.getGameType().equals(GameType.CONNECTFOUR)) {
      C4Lobbies.put(lobby.getID(), lobby);
    }
    else {
      TTTLobbies.put(lobby.getID(), lobby);
    }
  }
  public static void removeLobby(Lobby lobby) {
    lobbies.remove(lobby.getID());
    if (lobby.getGameType().equals(GameType.CONNECTFOUR)) {
      C4Lobbies.remove(lobby.getID());
    }
    else {
      TTTLobbies.remove(lobby.getID());
    }
  }
  public static void addJoinCode(String joinCode) {
    usedJoinCodes.add(joinCode);
  }
  public static boolean validJoinCode(String joinCode) {
    return !usedJoinCodes.contains(joinCode);
  }
  public static void removeJoinCode(String joinCode) {
    usedJoinCodes.remove(joinCode);
  }
}
