package engine;

public final class Piece {
    //VARIÁVEIS
    private final Player owner;

    //CONSTRUTOR
    public Piece(Player owner){
        if(owner == null){
            throw new IllegalArgumentException("Uma peça deve ter um dono.");
        }
        this.owner = owner;
    }

    //GETTERS
    public Player getOwner() { return owner; }
    public String getSymbol() { return owner.getSymbol(); }

    //MÉTODOS
    @Override
    public String toString(){
        return getSymbol();
    }
}