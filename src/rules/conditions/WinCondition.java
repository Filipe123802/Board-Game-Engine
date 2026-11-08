package rules.conditions;

import engine.Board;
import engine.Player;
import engine.Position;

public interface WinCondition {
    boolean hasWinner(Board board, Position lastMove, Player lastPlayer);
}