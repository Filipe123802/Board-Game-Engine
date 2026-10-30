package engine;

import java.util.Objects;

public final class Position {
    //VARIÁVEIS
    private final int row;
    private final int col;

    //CONSTRUTOR
    public Position(int row, int col){
        this.row = row;
        this.col = col;
    }

    //GETTERS
    public int getRow() { return row; }
    public int getCol() { return col; }

    //MÉTODOS
    public Position neighbor(int deltaRow, int deltaCol){
        return new Position(row + deltaRow, col + deltaCol);
    }

    @Override 
    public boolean equals(Object o){
        if(this == o) { return true; }
        if(!(o instanceof Position)) { return false; }
        Position other = (Position) o;
        return row == other.row && col == other.col;
    }

    @Override
    public int hashCode(){
        return Objects.hash(row, col);
    }

    @Override
    public String toString(){
        return "(" + (row + 1) + "," + (col + 1) + ")";
    }
}