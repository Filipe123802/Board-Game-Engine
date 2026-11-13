package rules.movement;

import engine.Board;
import engine.Move;
import engine.Player;
import exceptions.GameException;

public interface MovementRule {
    void validate(Board board, Move move, Player player) throws GameException;
}