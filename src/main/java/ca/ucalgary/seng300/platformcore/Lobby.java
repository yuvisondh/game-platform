package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.database.LobbyDatabase;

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
  private static int joinCodeLength = 6;

  public Lobby(String ID, GameType game, int capacity) {
    this.ID = ID;
    this.game = game;
    isPublic = true;
    players = new ArrayList<>();
    host = null;
    this.capacity = capacity;
    this.readyPlayers = 0;
    this.state = LobbyState.WAITING_FOR_PLAYERS;
    LobbyDatabase.createLobby(this);
    joinCode = generateJoinCode();
    LobbyDatabase.addJoinCode(joinCode);
  }

  public String getID() {return ID;}
  public void setID(String ID) {this.ID = ID;}

  public LobbyJoinResponse admitPlayer(Player player, String codeInput) {
    if (state.equals(LobbyState.WAITING_FOR_PLAYERS)) { //lobby must be waiting for players to add players
      assert players.size() < capacity; //waiting for players state assumes there is space

      if (!isPublic) {
        if (codeInput.isEmpty()) { //no access code entered
          return new LobbyJoinResponse(false, "Access code required", LobbyResponseType.PRIVATE);
        }
        else if (!codeInput.equals(joinCode)) {
          return new LobbyJoinResponse(false, "Incorrect access code", LobbyResponseType.PRIVATE);
        }
      }
      //user join attempt valid
      player.setState(PlayerState.IN_LOBBY);
      if (players.isEmpty()) { //player is first in the lobby, set as host
        setHost(player);
      }
      players.add(player);
      return new LobbyJoinResponse(true, "Successfully joined lobby " + ID, LobbyResponseType.SUCCESS);
    }
    else if (state.equals(LobbyState.FULL)) {
      return new LobbyJoinResponse(false, "Lobby is full", LobbyResponseType.FAILURE);
    }
    else { //lobby's game session is active
      return new LobbyJoinResponse(false, "Game is in progress", LobbyResponseType.FAILURE);
    }
  }

  public void removePlayer(Player player) {
    if (state.equals(LobbyState.WAITING_FOR_PLAYERS)) { //only removes player if lobby is not in a game
      player.setState(PlayerState.DASHBOARD);
      players.remove(player);
    }
  }
  public ArrayList<Player> getPlayers() {return players;}
  public void setPublicity(boolean publicity) {isPublic = publicity;}
  public void setState(LobbyState newState) {state = newState;}
  public String getJoinCode() {return joinCode;}

  /**
   * generates join code with alphanumeric characters of length set by joinCodeLength
   * @return join code string
   */
  public String generateJoinCode() {
    StringBuilder newCode = new StringBuilder();
    char[] characters = "abcdefghijklmnopqrtstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray(); //all alphanumeric characters for join code
    while (true) {
      for (int i = 0; i < joinCodeLength; i++) {
        newCode.append(characters[Misc.random(0, characters.length)]);
      }
      if (LobbyDatabase.validJoinCode(newCode.toString())) { //join code is not in lobby database, valid
        return newCode.toString();
      }
    }
  }
  private void setHost(Player newHost) {host = newHost;}
  public GameType getGameType() {return game;}

  /**
   * Starts the game for all players in the lobby.
   * @return A new Game object representing the started game.
   */
  public Game startGame() {
    this.readyPlayers = 0;
    for (Player player : players) {
      player.playGame();
    }
    this.state = LobbyState.IN_GAME;

    Game newGame = new Game(new ArrayList<>(players), game);

    return newGame;
  }

  public int getRemainingSpots() {
    return capacity - players.size();
  }
  public void deleteLobby() {
    LobbyDatabase.removeLobby(this);
    LobbyDatabase.removeJoinCode(joinCode);
  }

  /**
   * Allows a player to request a rematch after a game has ended. If the player is not already marked as ready for a rematch, they will be marked as ready and the number of ready players will be incremented. If all players in the lobby are ready for a rematch, the game will automatically start.
   * @param player The player requesting the rematch.
   */
  public void requestRematch(Player player) {
    if (player.isReadyForMatch()) return;
    player.readyForMatch();

    this.readyPlayers++;

    // Auto start if all players are ready, idk or we could let the host manually start the game
    if (this.readyPlayers == this.players.size()) {
      startGame();
    }
  }

  /**
   * Cancels the rematch and redirects all players back to the dashboard, then deletes the lobby.
   */
  public void cancelRematch() {
    for (Player player : this.players) {
      player.redirectToDashboard();
    }
    this.deleteLobby();
  }
}
