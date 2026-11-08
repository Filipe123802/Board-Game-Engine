package rules.placement;

import engine.Board;
import engine.Position;
import exceptions.InvalidMoveException;

public final class GravityPlacementRule implements PlacementRule {
    @Override
    public Position resolve(Board board, Position requested){
        int column = requested.getCol();

        if(!board.isInside(new Position(0,column))){
            throw new InvalidMoveException("A coluna " + column + " não existe.");
        }

        for(int row = board.getRows() - 1; row >= 0; row--){
            Position candidate = new Position(row,column);
            if(board.isEmpty(candidate)){
                return candidate;
            }
        }

        throw new InvalidMoveException("A coluna " + column + " está cheia.");
    }
    
    @Override
    public boolean needsRow(){
        return false;
    }
}