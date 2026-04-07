package ca.ucalgary.seng300.platformcore.game;

public class GridSpace {

    public int row;
    public int column;

    public GridSpace(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public String toString() {
        return row + ", " + column;
    }
}
