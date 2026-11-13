package rules.capture;

import java.util.List;

import engine.Board;
import engine.Move;
import engine.Player;
import engine.Position;
import exceptions.GameException;
import exceptions.InvalidMoveException;

public class JumpCaptureRule implements CaptureRule {
    //VARIÁVEIS
    private static final int[][] DIRECTIONS = {
        {-1, -1}, {-1, 1},
        { 1, -1}, { 1, 1}
    };

    //MÉTODOS
    private boolean canCaptureFrom(Board board, Position from, Player player) {
        for (int[] dir : DIRECTIONS) {
            Position middle = from.neighbor(dir[0], dir[1]);
            Position landing = middle.neighbor(dir[0], dir[1]);

            if (isOpponentAt(board, middle, player) && board.isInside(landing) && board.isEmpty(landing)) {
                return true;
            }
        }
        return false;
    }

    private boolean isOpponentAt(Board board, Position pos, Player player) {
        if (!board.isInside(pos) || board.isEmpty(pos)) {
            return false;
        }
        return board.getPiece(pos).getOwner() != player;
    }

    private boolean isOwnPieceAt(Board board, Position pos, Player player) {
        if (!board.isInside(pos) || board.isEmpty(pos)) {
            return false;
        }
        return board.getPiece(pos).getOwner() == player;
    }

    @Override
    public List<Position> positionsToCapture(Board board, Move move, Player player) throws GameException {
        if (move.isPlacement()) {
            return List.of();
        }

        Position from = move.getFrom();
        Position to = move.getTo();

        int dRow = to.getRow() - from.getRow();
        int dCol = to.getCol() - from.getCol();

        if (Math.abs(dRow) != 2 || Math.abs(dCol) != 2) {
            return List.of();
        }

        Position middle = from.neighbor(dRow / 2, dCol / 2);

        if (!isOpponentAt(board, middle, player)) {
            return List.of();
        }
        if (!board.isInside(to) || !board.isEmpty(to)) {
            throw new InvalidMoveException("Posição de destino inválida ou ocupada.");
        }
        return List.of(middle);
    }

    @Override
    public boolean hasAvailableCapture(Board board, Player player) {
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Position pos = new Position(row, col);
                if (isOwnPieceAt(board, pos, player) && canCaptureFrom(board, pos, player)) {
                    return true;
                }
            }
        }
        return false;
    }
}