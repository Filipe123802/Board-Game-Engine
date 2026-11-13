package config;

import java.util.HashSet;
import java.util.List;

import exceptions.InvalidConfigurationException;

public final class GameConfig {
    //VARIÁVEIS
    private final String name;
    private final int rows;
    private final int cols;
    private final List<String> symbols;
    private final RuleConfig placement;
    private final RuleConfig movement;
    private final RuleConfig capture; 
    private final RuleConfig winCondition;
    private final RuleConfig drawCondition;
    private final List<InitialPieceConfig> initialSetup;

    //CONSTRUTOR
    public GameConfig(String name, int rows, int cols, int playerCount, List<String> symbols, RuleConfig placement, RuleConfig movement, RuleConfig capture, RuleConfig winCondition, RuleConfig drawCondition, List<InitialPieceConfig> initialSetup) throws InvalidConfigurationException {
        if (name == null || name.isBlank()) {
            throw new InvalidConfigurationException("O jogo precisa de um nome (game).");
        }
        if (rows <= 0 || cols <= 0) {
            throw new InvalidConfigurationException("O tabuleiro precisa ter linhas e colunas maiores que zero (recebido: " + rows + "x" + cols + ").");
        }
        if (playerCount < 1) {
            throw new InvalidConfigurationException("O jogo precisa de pelo menos 1 jogador.");
        }
        if (symbols == null || symbols.size() != playerCount) {
            int got = (symbols == null) ? 0 : symbols.size();
            throw new InvalidConfigurationException("Foram informados " + got + " símbolos para " + playerCount + " jogadores.");
        }
        if (new HashSet<>(symbols).size() != symbols.size()) {
            throw new InvalidConfigurationException("Os símbolos dos jogadores não podem se repetir.");
        }
        if (placement == null && movement == null) {
            throw new InvalidConfigurationException("O jogo precisa ter pelo menos uma regra de placement ou de movement.");
        }
        this.name = name;
        this.rows = rows;
        this.cols = cols;
        this.symbols = List.copyOf(symbols);
        this.placement = placement;
        this.movement = movement;
        this.capture = capture;
        this.winCondition = requireRule(winCondition, "winCondition");
        this.drawCondition = requireRule(drawCondition, "drawCondition");

        if (initialSetup != null) {
            for (InitialPieceConfig piece : initialSetup) {
                if (piece.getPlayerIndex() >= playerCount) {
                    throw new InvalidConfigurationException("Peça inicial atribuída ao jogador índice " + piece.getPlayerIndex() + ", mas o jogo só tem " + playerCount + " jogadores.");
                }
                if (piece.getRow() >= rows || piece.getCol() >= cols) {
                    throw new InvalidConfigurationException("Peça inicial em (" + piece.getRow() + ", " + piece.getCol() + ") está fora do tabuleiro de tamanho " + rows + "x" + cols + ".");
                }
            }
            this.initialSetup = List.copyOf(initialSetup);
        } else {
            this.initialSetup = List.of();
        }
    }

    //GETTERS
    public String getName()                           { return name; }
    public int getRows()                              { return rows; }
    public int getCols()                              { return cols; }
    public List<String> getSymbols()                  { return symbols; }
    public RuleConfig getPlacement()                  { return placement; }
    public RuleConfig getMovement()                   { return movement; }
    public RuleConfig getCapture()                    { return capture; }
    public RuleConfig getWinCondition()               { return winCondition; }
    public RuleConfig getDrawCondition()              { return drawCondition; }
    public List<InitialPieceConfig> getInitialSetup() { return initialSetup; }

    //MÉTODOS
    private static RuleConfig requireRule(RuleConfig rule, String field) throws InvalidConfigurationException {
        if (rule == null) {
            throw new InvalidConfigurationException("Falta a regra " + field + " no arquivo.");
        }
        return rule;
    }
}