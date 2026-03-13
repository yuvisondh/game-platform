package ca.ucalgary.seng300.platformcore;

public class Misc {
  public static int random(int min, int max) {
    return (int)(Math.random() * (max - min) + min);
  }
}
