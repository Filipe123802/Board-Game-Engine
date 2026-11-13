package config;

import java.util.ArrayList;
import java.util.List;

import engine.Board;
import engine.Game;
import engine.Piece;
import engine.Player;
import engine.Position;
import rules.placement.PlacementRule;
import rules.movement.MovementRule;
import rules.capture.CaptureRule;
import rules.conditions.DrawCondition;
import rules.conditions.WinCondition;
import exceptions.InvalidConfigurationException;

public final class GameFactory {
    //CONSTRUTOR
    private GameFactory() { }

    //MÉTODOS
    public static Game create(GameConfig config, List<String> playerNames) throws InvalidConfigurationException {
        if (config == null) {
            throw new IllegalArgumentException("A configuração do jogo não pode ser nula.");
        }
        if (playerNames == null || playerNames.size() != config.getSymbols().size()) {
            throw new IllegalArgumentException("O jogo " + config.getName() + " precisa de exatamente " + config.getSymbols().size() + " jogadores.");
        }

        Board board = new Board(config.getRows(), config.getCols());
        List<Player> players = createPlayers(config.getSymbols(), playerNames);

        PlacementRule placement = (config.getPlacement() != null)
                ? RuleFactory.createPlacement(config.getPlacement())
                : null;

        MovementRule movement = (config.getMovement() != null)
                ? RuleFactory.createMovement(config.getMovement())
                : null;

        CaptureRule capture = RuleFactory.createCapture(config.getCapture());
        WinCondition win = RuleFactory.createWinCondition(config.getWinCondition());
        DrawCondition draw = RuleFactory.createDrawCondition(config.getDrawCondition());

        for (InitialPieceConfig initial : config.getInitialSetup()) {
            Player owner = players.get(initial.getPlayerIndex());
            Position pos = new Position(initial.getRow(), initial.getCol());
            board.place(pos, new Piece(owner));
        }
        return new Game(board, players, placement, movement, capture, win, draw);
    }

    private static List<Player> createPlayers(List<String> symbols, List<String> names) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < symbols.size(); i++) {
            players.add(new Player(names.get(i).trim(), symbols.get(i)));
        }
        return players;
    }
}