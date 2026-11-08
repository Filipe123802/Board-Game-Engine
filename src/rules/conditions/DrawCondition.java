package rules.conditions;

import engine.Board;
import engine.Position;

public interface DrawCondition {
    boolean isDraw(Board board, Position lastMove);
}