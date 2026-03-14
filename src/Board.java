// Piece describes the pieces on board

class Piece {
    
}

public class Board {
    private final int ROW_SIZE;
    private final int COL_SIZE;
    private final Piece[][] grid;

    public Board(int ROW_SIZE, int COL_SIZE) {
        this.ROW_SIZE = ROW_SIZE;
        this.COL_SIZE = COL_SIZE;
        this.grid = Piece[ROW_SIZE][COL_SIZE];
    }

}