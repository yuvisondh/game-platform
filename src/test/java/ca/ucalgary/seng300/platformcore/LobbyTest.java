package ca.ucalgary.seng300.platformcore;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class LobbyTest {
  static Lobby lobby;
  static Player player;

  @BeforeAll
  static void initializeLobbyAndPlayer() {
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
}