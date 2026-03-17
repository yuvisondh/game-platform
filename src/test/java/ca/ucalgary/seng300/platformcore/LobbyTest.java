package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.database.LobbyDatabase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class LobbyTest {
  Lobby lobby;
  Player player;

  @BeforeEach
  void initializeLobbyAndPlayer() {
    lobby = new Lobby("0", GameType.CONNECTFOUR, 2);
    player = new Player();
  }

  @Test
  void whenJoiningOpenPublicLobbyReturnSuccess() {
    LobbyJoinResponse expected = new LobbyJoinResponse(true, "Successfully joined lobby 0", LobbyResponseType.SUCCESS);
    LobbyJoinResponse actual = lobby.admitPlayer(player, "");
    assertEquals(expected, actual);
  }
  @Test
  void whenJoiningOpenPublicLobbyWithPlayerReturnSuccess() {
    lobby.admitPlayer(new Player(), "");
    assert lobby.getRemainingSpots() == 1;

    LobbyJoinResponse expected = new LobbyJoinResponse(true, "Successfully joined lobby 0", LobbyResponseType.SUCCESS);
    LobbyJoinResponse actual = lobby.admitPlayer(player, "");
    assertEquals(expected, actual);
  }
  @Test
  void whenJoiningFullLobbyReturnFailure() {
    lobby.setState(LobbyState.FULL);

    LobbyJoinResponse expected = new LobbyJoinResponse(false, "Lobby is full", LobbyResponseType.FAILURE);
    LobbyJoinResponse actual = lobby.admitPlayer(player, "");
    assertEquals(expected, actual);
  }
  @Test
  void whenJoiningInGameLobbyReturnFailure() {
    lobby.setState(LobbyState.IN_GAME);

    LobbyJoinResponse expected = new LobbyJoinResponse(false, "Game is in progress", LobbyResponseType.FAILURE);
    LobbyJoinResponse actual = lobby.admitPlayer(player, "");
    assertEquals(expected, actual);
  }
  @Test
  void whenJoiningGameOverLobbyReturnFailure() {
    lobby.setState(LobbyState.GAME_OVER);

    LobbyJoinResponse expected = new LobbyJoinResponse(false, "Game is in progress", LobbyResponseType.FAILURE);
    LobbyJoinResponse actual = lobby.admitPlayer(player, "");
    assertEquals(expected, actual);
  }
  @Test
  void whenJoiningPrivateLobbyNoCodeReturnPrivate() {
    lobby.setPublicity(false);

    LobbyJoinResponse expected = new LobbyJoinResponse(false, "Access code required", LobbyResponseType.PRIVATE);
    LobbyJoinResponse actual = lobby.admitPlayer(player, "");
    assertEquals(expected, actual);
  }
  @Test
  void whenJoiningPrivateLobbyWrongCodeReturnPrivate() {
    lobby.setPublicity(false);

    LobbyJoinResponse expected = new LobbyJoinResponse(false, "Incorrect access code", LobbyResponseType.PRIVATE);
    LobbyJoinResponse actual = lobby.admitPlayer(player, "a"); //join code cannot be 1 letter
    assertEquals(expected, actual);
  }
  @Test
  void whenJoiningPrivateLobbyCorrectCodeReturnSuccess() {
    lobby.setPublicity(false);

    LobbyJoinResponse expected = new LobbyJoinResponse(true, "Successfully joined lobby 0", LobbyResponseType.SUCCESS);
    LobbyJoinResponse actual = lobby.admitPlayer(player, lobby.getJoinCode());
    assertEquals(expected, actual);
  }
  @Test
  void whenPlayerJoinedLobbyStateIsINLOBBY() {
    LobbyJoinResponse expected = new LobbyJoinResponse(true, "Successfully joined lobby 0", LobbyResponseType.SUCCESS);
    LobbyJoinResponse actual = lobby.admitPlayer(player, "");
    assertEquals(expected, actual);
    assertEquals(player.getState(), PlayerState.IN_LOBBY);
  }
  @Test
  void whenPlayerRemovedLobbyIsEmpty() {
    lobby.admitPlayer(player, "");
    assertFalse(lobby.getPlayers().isEmpty());
    lobby.removePlayer(player);
    assertTrue(lobby.getPlayers().isEmpty());
  }
  @Test
  void whenPlayerRemovedStateIsDASHBOARD() {
    lobby.admitPlayer(player, "");
    assertFalse(lobby.getPlayers().isEmpty());
    lobby.removePlayer(player);
    assertTrue(lobby.getPlayers().isEmpty());
    assertEquals(player.getState(), PlayerState.DASHBOARD);
  }
  @Test
  void whenLobbyCreatedExistsInDatabase() {
    assertTrue(LobbyDatabase.lobbies.containsKey(lobby.getID()));
    assertEquals(LobbyDatabase.lobbies.get(lobby.getID()), lobby);
  }
  @Test
  void whenLobbyCreatedCodeExistsInDatabase() {
    assertTrue(LobbyDatabase.usedJoinCodes.contains(lobby.getJoinCode()));
  }
  @Test
  void whenLobbyCreatedExistsInDatabaseGameSpecificMap() {
    assertTrue(LobbyDatabase.C4Lobbies.containsKey(lobby.getID()));
    assertEquals(LobbyDatabase.C4Lobbies.get(lobby.getID()), lobby);
    assertFalse(LobbyDatabase.TTTLobbies.containsKey(lobby.getID()));
  }
  @Test
  void whenLobbyCreateWithOtherGameExistsInDatabaseGameSpecificMap() {
    Lobby lobby1 = new Lobby("1", GameType.TICTACTOE, 2);
    assertTrue(LobbyDatabase.TTTLobbies.containsKey(lobby1.getID()));
    assertEquals(lobby1, LobbyDatabase.TTTLobbies.get(lobby1.getID()));
    assertFalse(LobbyDatabase.TTTLobbies.containsKey(lobby.getID()));
  }
  @Test
  void whenLobbyDeletedDoesNotExistInDatabase() {
    lobby.deleteLobby();
    assertFalse(LobbyDatabase.lobbies.containsKey(lobby.getID()));
    assertFalse(LobbyDatabase.TTTLobbies.containsKey(lobby.getID()));
    assertFalse(LobbyDatabase.C4Lobbies.containsKey(lobby.getID()));
  }
  @Test
  void whenLobbyDeletedCodeDoesNotExistInDatabase() {
    lobby.deleteLobby();
    assertFalse(LobbyDatabase.usedJoinCodes.contains(lobby.getJoinCode()));
  }
}