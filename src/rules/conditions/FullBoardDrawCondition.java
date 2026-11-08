package rules.conditions;

import engine.Board;
import engine.Position;

public final class FullBoardDrawCondition implements DrawCondition {
    @Override
    public boolean isDraw(Board board, Position lastMove){
        return board.isFull();
    }
}