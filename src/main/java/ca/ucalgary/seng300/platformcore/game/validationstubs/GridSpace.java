package ca.ucalgary.seng300.platformcore.game.validationstubs;

public class GridSpace {
    private int row;
    private int column;

    public GridSpace(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() { return row; }

    public int getColumn() { return column; }

}
