package engine;

import exceptions.InvalidPositionException;
import exceptions.OccupiedPositionException;

public class Board {
    //VARIÁVEIS
    private final int rows;
    private final int cols;
    private final Piece[][] cells;

    //CONSTRUTOR
    public Board(int rows, int cols){
        if(rows <= 0 || cols <= 0){
            throw new IllegalArgumentException("O tabuleiro precisa ter pelo menos 1 linha e 1 coluna.");
        }
        this.rows = rows;
        this.cols = cols;
        this.cells = new Piece[rows][cols];
    }

    //GETTERS
    public int getRows() { return rows; }
    public int getCols() { return cols; }

    //MÉTODOS
    public boolean isInside(Position pos){
        if(pos == null){
            return false;
        }
        return pos.getRow() >= 0 && pos.getRow() < rows && pos.getCol() >= 0 && pos.getCol() < cols;
    }

    public boolean isEmpty(Position pos){
        checkInside(pos);
        return cells[pos.getRow()][pos.getCol()] == null;
    }

    public Piece getPiece(Position pos){
        checkInside(pos);
        return cells[pos.getRow()][pos.getCol()];
    }

    public boolean isFull(){
        for(int r = 0; r < rows; r++){
            for(int c = 0; c < cols; c++){
                if(cells[r][c] == null){
                    return false;
                }
            }
        }
        return true;
    }

    public int countPieces(Player player) {
        if (player == null) {
            return 0;
        }
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Piece piece = cells[r][c];
                if (piece != null && piece.getOwner() == player) {
                    count++;
                }
            }
        }
        return count;
    }

    public int countTotalPieces() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (cells[r][c] != null) {
                    count++;
                }
            }
        }
        return count;
    }

    public void place(Position pos, Piece piece){
        if(piece == null){
            throw new IllegalArgumentException("Nao é possível colocar uma peça vazia.");
        }
        checkInside(pos);
        if(!isEmpty(pos)){
            throw new OccupiedPositionException(pos);
        }
        cells[pos.getRow()][pos.getCol()] = piece;
    }

    public Piece remove(Position pos){
        checkInside(pos);
        if (isEmpty(pos)) {
            throw new IllegalArgumentException("Nao há peça para remover na posição " + pos + ".");
        }
        Piece removed = cells[pos.getRow()][pos.getCol()];
        cells[pos.getRow()][pos.getCol()] = null;
        return removed;
    }

    public void movePiece(Position from, Position to){
        Piece piece = remove(from);
        try {
            place(to, piece);
        } catch (RuntimeException e) {
            cells[from.getRow()][from.getCol()] = piece;
            throw e;
        }
    }

    private void checkInside(Position pos){
        if(!isInside(pos)){
            throw new InvalidPositionException(pos);
        }
    }
}