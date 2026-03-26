package main.java.ca.ucalgary.seng300.platformcore.game;

public class Board {
    private final int ROW_SIZE;
    private final int COL_SIZE;
    private final Piece[][] grid;

    public Board(int rowSize, int colSize) {
        ROW_SIZE = rowSize;
        COL_SIZE = colSize;
        this.grid = new Piece[ROW_SIZE][COL_SIZE];
    }

    public void updateCell(int row, int col, Piece piece) {
        grid[row][col] = piece;
    }

    public Piece getCellPiece(int row, int col) {return grid[row][col];}
}