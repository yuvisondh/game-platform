package ca.ucalgary.seng300.platformcore;

public class Misc {
  public static int random(int min, int max) {
    return (int)(Math.random() * (max - min) + min);
  }

  public static boolean inBounds(GridSpace[][] grid, int[] coord) {
    return coord[0] >= 0 && coord[0] < grid.length && coord[1] >= 0 && coord[1] < grid[0].length;
  }
}
