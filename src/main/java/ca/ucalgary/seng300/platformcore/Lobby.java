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
  private int readyPlayers;

  public Lobby() {
    this.readyPlayers = 0;
  }

  public String getID() {return ID;}
  public void setID(String ID) {this.ID = ID;}
  public boolean admitPlayer(Player player) {
    player.setState(PlayerState.IN_LOBBY);
    return true;
  }
  public ArrayList<Player> getPlayers() {return players;}
  public void removePlayer (Player player) {
    player.setState(PlayerState.DASHBOARD);
  }
  public void setPublicity(boolean publicity) {isPublic = publicity;}
  public void setState(LobbyState newState) {state = newState;}
  public String getJoinCode() {return joinCode;}
  private void setHost(Player newHost) {host = newHost;}
  private void updateState() {}
  public Game startGame() {
    this.readyPlayers = 0;
    for (Player player : players) {
      player.setState(PlayerState.IN_GAME);
    }
    return new Game();
  }
  public int getRemainingSpots() {return 0;}
  public void deleteLobby() {}

  public void requestRematch(Player player) {
    player.readyForMatch();

    // Assuming there is no duplicate from the same player
    this.readyPlayers++;
    if (this.readyPlayers == this.players.size()) {
      startGame();
    }
  }
}
