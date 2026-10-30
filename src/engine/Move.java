package engine;

public final class Move {
    //VARIÁVEIS
    private final Position from;
    private final Position to;

    //CONSTRUTOR
    private Move(Position from, Position to){
        if(to == null){
            throw new IllegalArgumentException("A posicao de destino nao pode ser nula.");
        }
        this.from = from;
        this.to = to;
    }

    //GETTERS
    public Position getFrom() { return from; }
    public Position getTo() { return to; }

    //MÉTODOS
    public boolean isPlacement() {
        return from == null;
    }

    public static Move placement(Position to) {
        return new Move(null, to);
    }

    public static Move movement(Position from, Position to) {
        if (from == null) {
            throw new IllegalArgumentException("A posição de origem não pode ser nula em uma movimentação.");
        }
        return new Move(from, to);
    }

    @Override
    public String toString() {
        if (isPlacement()) {
            return "Move{to = " + to + "}";
        }

        return "Move{from = " + from + ", to = " + to + "}";
    }
}