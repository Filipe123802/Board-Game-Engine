package rules.movement;

import engine.Board;
import engine.Move;
import engine.Player;
import engine.Position;
import exceptions.GameException;
import exceptions.InvalidMoveException;

public class OrthogonalMovementRule implements MovementRule {
    //VARIÁVEIS
    private final int maxDistance;

    //CONSTRUTOR
    public OrthogonalMovementRule() {
        this(1);
    }

    public OrthogonalMovementRule(int maxDistance) {
        if (maxDistance < 1) {
            throw new IllegalArgumentException("A distância máxima deve ser no mínimo 1.");
        }
        this.maxDistance = maxDistance;
    }

    //MÉTODOS
    @Override
    public void validate(Board board, Move move, Player player) throws GameException {
        if (move.isPlacement()) {
            throw new InvalidMoveException("Este jogo não permite jogadas de colocação direta.");
        }

        Position from = move.getFrom();
        Position to = move.getTo();

        int dRow = to.getRow() - from.getRow();
        int dCol = to.getCol() - from.getCol();

        int absRow = Math.abs(dRow);
        int absCol = Math.abs(dCol);

        boolean isHorizontal = (absRow == 0 && absCol > 0);
        boolean isVertical = (absCol == 0 && absRow > 0);

        if (!isHorizontal && !isVertical) {
            throw new InvalidMoveException("O movimento deve ser na horizontal ou na vertical.");
        }

        int distance = Math.max(absRow, absCol);
        if (distance > maxDistance) {
            throw new InvalidMoveException("O movimento não pode ultrapassar " + maxDistance + " casa(s).");
        }

        if (distance > 1) {
            int stepRow = Integer.signum(dRow);
            int stepCol = Integer.signum(dCol);

            Position current = from.neighbor(stepRow, stepCol);
            while (!current.equals(to)) {
                if (!board.isEmpty(current)) {
                    throw new InvalidMoveException("Há uma peça bloqueando o caminho em " + current + ".");
                }
                current = current.neighbor(stepRow, stepCol);
            }
        }
    }
}