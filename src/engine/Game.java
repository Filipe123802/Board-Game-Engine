package engine;

import java.util.List;

import rules.capture.CaptureRule;
import rules.movement.MovementRule;
import rules.capture.NoCaptureRule;
import rules.conditions.DrawCondition;
import rules.conditions.WinCondition;
import rules.placement.PlacementRule;
import exceptions.GameException;
import exceptions.InvalidMoveException;

public final class Game {
    //VARIÁVEIS
    private final Board board;
    private final TurnManager turns;
    private final GameState state;

    private final PlacementRule placementRule;
    private final MovementRule movementRule;
    private final CaptureRule captureRule;
    private final WinCondition winCondition;
    private final DrawCondition drawCondition;

    //CONSTRUTOR
    public Game(Board board, List<Player> players, PlacementRule placementRule, MovementRule movementRule, CaptureRule captureRule, WinCondition winCondition, DrawCondition drawCondition){
        this.board = requireNonNull(board, "O jogo precisa de um tabuleiro.");
        this.turns = new TurnManager(players);
        this.state = new GameState();

        if (placementRule == null && movementRule == null) {
            throw new IllegalArgumentException("O jogo precisa de pelo menos uma regra de colocação ou de movimento.");
        }
        this.placementRule = placementRule;
        this.movementRule = movementRule;
        this.captureRule = (captureRule != null) ? captureRule : new NoCaptureRule();

        this.winCondition = requireNonNull(winCondition, "O jogo precisa de uma condição de vitória.");
        this.drawCondition = requireNonNull(drawCondition, "O jogo precisa de uma condição de empate.");
        
    }

    public Game(Board board, List<Player> players, PlacementRule placementRule, WinCondition winCondition, DrawCondition drawCondition) {
        this(board, players, placementRule, null, new NoCaptureRule(), winCondition, drawCondition);
    }

    //GETTERS
    public Board getBoard() { return board; }
    public Player getCurrentPlayer() { return turns.getCurrentPlayer(); }
    public int getTurnNumber() { return turns.getTurnNumber(); }
    public GameStatus getStatus() { return state.getStatus(); }
    public Player getWinner() { return state.getWinner(); }

    //MÉTODOS
    public boolean isOver() {
        return state.isOver();
    }

    public boolean isPlacementGame() {
        return placementRule != null;
    }

    public boolean isMovementGame() {
        return movementRule != null;
    }

    public boolean needsRow() {
        return placementRule != null && placementRule.needsRow();
    }

    public Position playMove(Move move) throws GameException {
        if(state.isOver()){
            throw new IllegalStateException("A partida já terminou.");
        }
        if(move == null){
            throw new IllegalArgumentException("O movimento não pode ser nulo.");
        }

        Player current = turns.getCurrentPlayer();
        Position finalPosition;

        if (move.isPlacement()) {
            finalPosition = handlePlacement(move, current);
        } else {
            finalPosition = handleMovement(move, current);
        }

        if (winCondition.hasWinner(board, finalPosition, current)) {
            state.declareWinner(current);
        } else if (drawCondition.isDraw(board, finalPosition)) {
            state.declareDraw();
        } else {
            turns.nextTurn();
        }
        return finalPosition;
    }

    public Position playMove(Position requested) throws GameException {
        return playMove(Move.placement(requested));
    }

    private Position handlePlacement(Move move, Player current) throws GameException {
        if (placementRule == null) {
            throw new InvalidMoveException("Este jogo não permite jogadas de colocação.");
        }

        Position target = placementRule.resolve(board, move.getTo());
        board.place(target, new Piece(current));
        return target;
    }

    private Position handleMovement(Move move, Player current) throws GameException {
        if (movementRule == null) {
            throw new InvalidMoveException("Este jogo não permite movimentação de peças.");
        }

        Position from = move.getFrom();
        Position to = move.getTo();

        if (!board.isInside(from)) {
            throw new InvalidMoveException("A posição de origem " + from + " está fora do tabuleiro.");
        }
        if (board.isEmpty(from)) {
            throw new InvalidMoveException("Não há peça na posição de origem " + from + ".");
        }
        if (board.getPiece(from).getOwner() != current) {
            throw new InvalidMoveException("A peça em " + from + " pertence ao outro jogador.");
        }
        if (!board.isInside(to)) {
            throw new InvalidMoveException("A posição de destino " + to + " está fora do tabuleiro.");
        }
        if (!board.isEmpty(to)) {
            throw new InvalidMoveException("A posição de destino " + to + " já está ocupada.");
        }

        List<Position> captured = captureRule.positionsToCapture(board, move, current);

        if (captured.isEmpty()) {
            if (captureRule.hasAvailableCapture(board, current)) {
                throw new InvalidMoveException("Há uma captura obrigatória disponível.");
            }
            movementRule.validate(board, move, current);
        } 
        else {
            for (Position capturedPos : captured) {
                board.remove(capturedPos);
            }
        }
        board.movePiece(from, to);

        return to;
    }

    private static <T> T requireNonNull(T value, String message){
        if(value == null){
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}