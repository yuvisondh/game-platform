package ca.ucalgary.seng300.platformcore;

public class GameMove {
  public int row;
  public int col;
  public GridSpace move;
  public GameMove(int row, int col, GridSpace move) {
    this.row = row;
    this.col = col;
    this.move = move;
  }
}
