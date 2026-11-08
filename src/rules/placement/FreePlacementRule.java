package rules.placement;

import engine.Board;
import engine.Position;

public final class FreePlacementRule implements PlacementRule{
    @Override
    public Position resolve(Board board, Position requested){
        return requested;
    } 
}