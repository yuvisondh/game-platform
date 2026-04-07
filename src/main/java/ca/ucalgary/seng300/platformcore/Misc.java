package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.platformcore.game.Piece;

public class Misc {
  public static int random(int min, int max) {
    return (int)(Math.random() * (max - min) + min);
  }

  public static boolean inBounds(Piece[][] board, int[] coord) {
    return coord[0] >= 0 && coord[0] < board.length && coord[1] >= 0 && coord[1] < board[0].length;
  }
}
