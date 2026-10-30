package engine;

import java.util.List;

public class TurnManager {
    //VARIÁVEIS
    private final List<Player> players;
    private int currentIndex;
    private int turnNumber;

    //CONSTRUTOR
    public TurnManager(List<Player> players){
        if(players == null || players.size() < 2){
            throw new IllegalArgumentException("O jogo precisa de pelo menos 2 jogadores");
        }
        this.players = List.copyOf(players);
        this.currentIndex = 0;
        this.turnNumber = 1;
    }

    //GETTERS
    public List<Player> getPlayers() { return players; }
    public int getTurnNumber()       { return turnNumber; }
    public Player getCurrentPlayer() { return players.get(currentIndex); }

    //MÉTODOS
    public void nextTurn(){
        currentIndex = (currentIndex + 1) % players.size();
        turnNumber++;
    }
}