package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;

public enum LobbyResponseType implements Serializable {
  SUCCESS, //user entered into lobby
  FAILURE, //user cannot join lobby
  PRIVATE //user must enter access code
}
