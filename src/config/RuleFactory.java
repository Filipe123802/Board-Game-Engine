package config;

import java.util.Map;

import rules.capture.*;
import rules.conditions.*;
import rules.movement.*;
import rules.placement.*;
import exceptions.InvalidConfigurationException;

public final class RuleFactory {
    //INTERFACE
    @FunctionalInterface
    private interface Creator<T> {
        T create(RuleConfig config) throws InvalidConfigurationException;
    }

    //MAPAS DE REGISTRO
    private static final Map<String,Creator<PlacementRule>> PLACEMENTS = Map.of(
        "EMPTY_POSITION", c -> new FreePlacementRule(),
        "GRAVITY",        c -> new GravityPlacementRule()
    );

    private static final Map<String,Creator<MovementRule>> MOVEMENTS = Map.of(
        "DIAGONAL",   c -> new DiagonalMovementRule(c.getInt("maxDistance")),
        "ORTHOGONAL", c -> new OrthogonalMovementRule(c.getInt("maxDistance"))
    );

    private static final Map<String,Creator<CaptureRule>> CAPTURES = Map.of(
        "NONE", c -> new NoCaptureRule(),
        "JUMP", c -> new JumpCaptureRule()
    );

    private static final Map<String,Creator<WinCondition>> WIN_CONDITIONS = Map.of(
        "ALIGNMENT",      c -> new AlignmentWinCondition(c.getInt("quantity")),
        "ELIMINATION",    c -> new EliminationWinCondition(),
        "REACH_POSITION", c -> new ReachPositionWinCondition()
    );

    private static final Map<String,Creator<DrawCondition>> DRAW_CONDITIONS = Map.of(
        "NONE",       c -> new NoDrawCondition(),
        "FULL_BOARD", c -> new FullBoardDrawCondition()
    );

    //CONSTRUTOR
    private RuleFactory() { }

    //MÉTODOS
    public static PlacementRule createPlacement(RuleConfig config) throws InvalidConfigurationException {
        if (config == null) {
            return null;
        }
        return create(PLACEMENTS, config, "Regra de colocação");
    }

    public static MovementRule createMovement(RuleConfig config) throws InvalidConfigurationException {
        if (config == null) {
            return null;
        }
        return create(MOVEMENTS, config, "Regra de movimento");
    }

    public static CaptureRule createCapture(RuleConfig config) throws InvalidConfigurationException {
        if (config == null) {
            throw new InvalidConfigurationException("A regra de captura é obrigatória.");
        }
        return create(CAPTURES, config, "Regra de captura");
    }

    public static WinCondition createWinCondition(RuleConfig config) throws InvalidConfigurationException {
         if (config == null) {
            throw new InvalidConfigurationException("A regra de vitória é obrigatória.");
        }
        return create(WIN_CONDITIONS, config, "Regra de vitória");
    }

    public static DrawCondition createDrawCondition(RuleConfig config) throws InvalidConfigurationException {
         if (config == null) {
            throw new InvalidConfigurationException("A regra de empate é obrigatória.");
        }
        return create(DRAW_CONDITIONS, config, "Regra de empate");
    }

    private static <T> T create(Map<String,Creator<T>> registry, RuleConfig config, String kind) throws InvalidConfigurationException {
        Creator<T> creator = registry.get(config.getType());
        if (creator == null) {
            throw new InvalidConfigurationException(kind + " " + config.getType() + " não reconhecida.");
        }
        try {
            return creator.create(config);
        } catch (IllegalArgumentException e) {
            throw new InvalidConfigurationException(kind + " " + config.getType() + ": " + e.getMessage());
        }
    }
}