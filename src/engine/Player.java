package engine;

public final class Player {
    //VARIÁVEIS
    private final String name;
    private final String symbol;

    //CONSTRUTOR
    public Player(String name, String symbol){
        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("O nome do jogador não pode ser vazio.");
        }
        if(symbol == null || symbol.isBlank()){
            throw new IllegalArgumentException("O símbolo do jogador não pode ser vazio.");
        }
        this.name = name;
        this.symbol = symbol;
    }

    //GETTERS
    public String getName() { return name; }
    public String getSymbol() { return symbol; }

    //MÉTODOS
    @Override 
    public String toString(){
        return name + " (" + symbol + ")";
    }
}