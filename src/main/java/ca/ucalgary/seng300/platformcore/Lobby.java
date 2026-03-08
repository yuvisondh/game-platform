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
    this.state = LobbyState.WAITING_FOR_PLAYERS;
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
      player.playGame();
    }
    return new Game();
  }
  public int getRemainingSpots() {
    return capacity - players.size();
  }
  public void deleteLobby() {}

  public void requestRematch(Player player) {
    if (player.isReadyForMatch()) return;
    player.readyForMatch();

    this.readyPlayers++;

    // Auto start if all players are ready, idk or we could let the host manually start the game
    if (this.readyPlayers == this.players.size()) {
      startGame();
    }
  }

  public void cancelRematch() {
    for (Player player : this.players) {
      player.redirectToDashboard();
    }
    this.deleteLobby();
  }
}
