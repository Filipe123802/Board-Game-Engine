package rules.capture;

import java.util.List;

import engine.Board;
import engine.Move;
import engine.Player;
import engine.Position;
import exceptions.GameException;

public interface CaptureRule {
    List<Position> positionsToCapture(Board board, Move move, Player player) throws GameException;
    boolean hasAvailableCapture(Board board, Player player);
}