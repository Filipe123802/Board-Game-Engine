package rules.placement;

import engine.Board;
import engine.Position;

public interface PlacementRule {
    Position resolve(Board board, Position requested);
    
    default boolean needsRow() {
        return true;
    }
}