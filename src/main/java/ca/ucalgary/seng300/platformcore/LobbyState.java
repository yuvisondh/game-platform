package ca.ucalgary.seng300.platformcore;

public enum LobbyState {
  FULL, //lobby is at max capacity
  OPEN, //lobby has space and is accepting players
  CLOSED, //lobby is not accepting players
  EMPTY //lobby has no players
}
