package ca.ucalgary.seng300.platformcore;

public class LobbyJoinResponse {
  public boolean success;
  public String message;
  public LobbyResponseType type;

  public LobbyJoinResponse(boolean success, String message, LobbyResponseType type) {
    this.success = success;
    this.message = message;
    this.type = type;
  }
}
