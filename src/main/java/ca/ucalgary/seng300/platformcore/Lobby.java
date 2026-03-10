package ca.ucalgary.seng300.platformcore;

import java.util.ArrayList;

public class Lobby {
  private String ID;
  private GameType game;
  private boolean isPublic;
  private String joinCode;
  private ArrayList<Player> players;
  private Player host;
  private int capacity;
  private LobbyState state;

  public Lobby() {

  }

  public String getID() {return ID;}
  public void setID(String ID) {this.ID = ID;}
  public boolean admitPlayer(Player player) {
    if (state.equals(LobbyState.OPEN) || state.equals(LobbyState.EMPTY)) {
      assert players.size() < capacity;
      players.add(player);
      if (state.equals(LobbyState.EMPTY)) {
        setHost(player);
      }
      updateState();
      return true;
    }
    return false;
  }
  public void removePlayer(Player player) {
    if (!state.equals(LobbyState.CLOSED)) {
      players.remove(player);
    }
  }
  public void setPublicity(boolean publicity) {isPublic = publicity;}
  public String getJoinCode() {return joinCode;}
  private void setHost(Player newHost) {host = newHost;}
  private void updateState() {
    if (players.isEmpty()) {
      state = LobbyState.EMPTY;
    }
    else if (players.size() < capacity) {
      state = LobbyState.OPEN;
    }
    else {
      state = LobbyState.FULL;
    }
  }
  public Game startGame() {
    return new Game();
  }
  public int getRemainingSpots() {return 0;}
  public void deleteLobby() {}


}
