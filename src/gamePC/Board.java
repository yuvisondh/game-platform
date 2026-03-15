// Piece describes the pieces on board
// Currently assumes board is for connect4
// will edit it later to make it for a generic case

public class Board {
    private final int ROW_SIZE;
    private final int COL_SIZE;
    private final Piece[][] grid;

    public Board(int rowSize, int colSize) {
        if (rowSize < 2 || colSize <2) {
            throw new IllegalArgumentException("Cannot have boards of this size");
        }
        ROW_SIZE = rowSize;
        COL_SIZE = colSize;
        this.grid = new Piece[ROW_SIZE][COL_SIZE];
    }

    public void updateCell(int row, int col, Piece piece) {
        grid[row][col] = piece;
    }
}