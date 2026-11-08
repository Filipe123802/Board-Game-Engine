package rules.conditions;

import engine.Board;
import engine.Player;
import engine.Position;

public class EliminationWinCondition implements WinCondition {
    @Override
    public boolean hasWinner(Board board, Position lastMove, Player lastPlayer) {
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Position pos = new Position(row, col);
                if (!board.isEmpty(pos)) {
                    Player owner = board.getPiece(pos).getOwner();
                    if (owner != lastPlayer) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}