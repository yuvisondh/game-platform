package ca.ucalgary.seng300.platformcore;

import java.util.ArrayList;
import java.util.Arrays;

public class Bot {
  private String name;
  private int ELO;

  public Bot(String name, int ELO) {
    this.name = name;
    this.ELO = ELO;
  }
  private static int[] findForcedMove(GridSpace[][] grid, GridSpace piece, int target) {
    for (int i = grid.length-1; i >= 0; i--) { //starts in bottom left corner, more efficient for C4
      for (int j = 0; j < grid[i].length; j++) {
        int[] result = checkCell(grid, new int[]{i,j}, piece, 0, null, true, target-1);
        if (result[2] >= target-1) {
          return new int[]{result[0], result[1]};
        }
      }
    }
    return new int[]{-1, -1};
  }

  private static int[] checkCell(GridSpace[][] grid, int[] coord, GridSpace piece, int line, Direction dir, boolean continuous, int target) {
    if (dir == null) {
      if (grid[coord[0]][coord[1]] != piece) {
        return new int[]{0,0,-1};
      }
      ArrayList<Direction> directions = new ArrayList<>(Arrays.asList(Direction.values()));
      directions.remove(Direction.STAY);

      for (Direction direction : directions) {
        if (!Misc.inBounds(grid, direction.move(coord))) {
          continue;
        }
        int[] result = checkCell(grid, direction.move(coord), piece, 1, direction, continuous, target);
        if (result[2] >= target) {
          return result;
        }
      }
      return new int[]{0,0,-1};
    }
    if (grid[coord[0]][coord[1]] == piece) {
      if (Misc.inBounds(grid, dir.move(coord))) {
        return checkCell(grid, dir.move(coord), piece, line+1, dir, continuous, target);
      }
      return new int[]{-1,-1,line};
    }
    else if (grid[coord[0]][coord[1]] == GridSpace.EMPTY) {
      if (continuous && Misc.inBounds(grid, dir.move(coord))) {
        return new int[]{coord[0], coord[1], checkCell(grid, dir.move(coord), piece, line, dir, false, target)[2]};
      }
      return new int[]{coord[0],coord[1],line};
    }
    return new int[]{0,0,-1};
  }
}
