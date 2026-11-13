package rules.capture;

import java.util.List;

import engine.Board;
import engine.Move;
import engine.Player;
import engine.Position;

public class NoCaptureRule implements CaptureRule {
    @Override
    public List<Position> positionsToCapture(Board board, Move move, Player player) {
        return List.of();
    }

    @Override
    public boolean hasAvailableCapture(Board board, Player player) {
        return false;
    }
}