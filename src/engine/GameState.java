package engine;

public class GameState {
    //VARIÁVEIS
    private GameStatus status;
    private Player winner;

    //CONSTRUTOR
    public GameState(){
        this.status = GameStatus.IN_PROGRESS;
        this.winner = null;
    }

    //GETTERS
    public GameStatus getStatus() { return status; }
    public Player getWinner() { return winner; }

    //MÉTODOS
    public boolean isOver() {
        return status != GameStatus.IN_PROGRESS;
    }
    
    public void declareWinner(Player player){
        if(player == null){
            throw new IllegalArgumentException("O vencedor não pode ser vazio.");
        }
        checkNotOver();
        this.status = GameStatus.WIN;
        this.winner = player;
    }

    public void declareDraw(){
        checkNotOver();
        this.status = GameStatus.DRAW;
    }

    private void checkNotOver(){
        if(isOver()){
            throw new IllegalStateException("A partida já terminou.");
        }
    }
}