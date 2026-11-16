package ui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import config.GameConfig;
import config.GameFactory;
import config.GameLoader;
import config.RuleFactory;
import engine.Board;
import engine.Game;
import engine.GameStatus;
import engine.Move;
import engine.Piece;
import engine.Player;
import engine.Position;
import exceptions.GameException;
import exceptions.InvalidConfigurationException;

public final class ConsoleUI {
    //VARIÁVEIS
    private static final String RESET = "\u001B[0m";
    private static final String[] COLORS = {
        "\u001B[31m",  // vermelho
        "\u001B[33m",  // amarelo
        "\u001B[34m",  // azul
        "\u001B[32m"   // verde
    };
    private final Scanner in = new Scanner(System.in);
    private final Path gamesFolder;

    //CONSTRUTOR
    public ConsoleUI(Path gamesFolder) {
        this.gamesFolder = gamesFolder;
    }

    //MÉTODOS
    public void start() {
        System.out.println("=== Motor de Jogos de Tabuleiro ===");

        boolean playAgain = true;
        while (playAgain) {
            GameConfig config = chooseGame();
            if (config == null) {
                break;
            }

            try {
                List<String> names = askNames(config);
                Game game = GameFactory.create(config, names);
                play(game, config);
            } catch (InvalidConfigurationException e) {
                System.out.println("Erro ao carregar o jogo: " + e.getMessage());
            }

            playAgain = askYesNo("Jogar novamente? (s/n): ");
        }
        System.out.println("Até a próxima!");
    }

    private GameConfig chooseGame() {
        List<GameConfig> configs = new ArrayList<>();
        try {
            for (Path file : GameLoader.listGames(gamesFolder)) {
                try {
                    GameConfig config = GameLoader.load(file);
                    checkRules(config);
                    configs.add(config);
                } catch (InvalidConfigurationException e) {
                    System.out.println("Aviso: " + file.getFileName() + " foi ignorado. " + e.getMessage());
                }
            }
        } catch (InvalidConfigurationException e) {
            System.out.println("Erro: " + e.getMessage());
            return null;
        }

        if (configs.isEmpty()) {
            System.out.println("Nenhum jogo válido encontrado na pasta " + gamesFolder + ".");
            return null;
        }

        System.out.println();
        System.out.println("Selecione o jogo:");
        for (int i = 0; i < configs.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + configs.get(i).getName());
        }
        System.out.println("  0 - Sair");
        int option = readOption("Opção: ", 0, configs.size());
        if(option == 0){
            return null;
        }
        return configs.get(option - 1);
    }

    private static void checkRules(GameConfig config) throws InvalidConfigurationException {
        if (config.getPlacement() != null) {
            RuleFactory.createPlacement(config.getPlacement());
        }
        if (config.getMovement() != null) {
            RuleFactory.createMovement(config.getMovement());
        }
        if (config.getCapture() != null) {
            RuleFactory.createCapture(config.getCapture());
        }
        RuleFactory.createWinCondition(config.getWinCondition());
        RuleFactory.createDrawCondition(config.getDrawCondition());
    }

    private List<String> askNames(GameConfig config) {
        List<String> symbols = config.getSymbols();
        List<String> names = new ArrayList<>();

        for (int i = 0; i < symbols.size(); i++) {
            String name = "";
            while (name.isBlank()) {
                System.out.print("Nome do jogador " + (i + 1) + " (" + paint(symbols.get(i), i) + "): ");
                name = in.nextLine().trim();
                if (name.isBlank()) {
                    System.out.println("O nome não pode ser vazio.");
                }
            }
            names.add(name);
        }
        return names;
    }

    private void play(Game game, GameConfig config) {
        while (!game.isOver()) {
            printBoard(game.getBoard(), config);

            Player current = game.getCurrentPlayer();
            System.out.println("Rodada " + game.getTurnNumber() + " - vez de " + current.getName() + " (" + paint(current, config) + ")");

            Move move = askMove(game);
            try {
                game.playMove(move);

                if (move.isPlacement() && !game.needsRow()) {
                    System.out.println("Peça inserida na coluna!");
                }
            } catch (GameException e) {
                System.out.println("Jogada inválida: " + e.getMessage());
            }
        }
        printBoard(game.getBoard(), config);
        showResult(game, config);
    }

    private Move askMove(Game game) {
        if (game.isPlacementGame()) {
            if (game.needsRow()) {
                int[] n = readNumbers("Digite linha e coluna da jogada (ex: 2 3): ", 2);
                return Move.placement(new Position(n[0] - 1, n[1] - 1));
            }
            int[] n = readNumbers("Digite a coluna: ", 1);
            return Move.placement(new Position(0, n[0] - 1));
        }
        int[] n = readNumbers("Digite origem e destino (ex: 3 2 4 3): ", 4);
        Position from = new Position(n[0] - 1, n[1] - 1);
        Position to = new Position(n[2] - 1, n[3] - 1);
        return Move.movement(from, to);
    }

    private void showResult(Game game, GameConfig config) {
        if (game.getStatus() == GameStatus.WIN) {
            Player winner = game.getWinner();
            System.out.println("Fim de jogo! " + winner.getName() + " (" + paint(winner, config) + ") venceu!");
        } else {
            System.out.println("Fim de jogo! Deu empate.");
        }
    }

    private void printBoard(Board board, GameConfig config) {
        System.out.println();

        StringBuilder header = new StringBuilder("    ");
        StringBuilder line = new StringBuilder("   +");
        for (int c = 0; c < board.getCols(); c++) {
            header.append(String.format(" %-3d", c + 1));
            line.append("---+");
        }
        System.out.println(header);
        System.out.println(line);

        for (int r = 0; r < board.getRows(); r++) {
            StringBuilder row = new StringBuilder(String.format("%2d |", r + 1));
            for (int c = 0; c < board.getCols(); c++) {
                Piece piece = board.getPiece(new Position(r, c));
                String cell = (piece == null) ? " " : paint(piece.getOwner(), config);
                row.append(" ").append(cell).append(" |");
            }
            System.out.println(row);
            System.out.println(line);
        }
    }

    private String paint(Player player, GameConfig config) {
        int index = config.getSymbols().indexOf(player.getSymbol());
        return paint(player.getSymbol(), index);
    }

    private String paint(String symbol, int index) {
        return COLORS[index % COLORS.length] + symbol + RESET;
    }

    private int[] readNumbers(String prompt, int count) {
        while (true) {
            System.out.print(prompt);
            String[] parts = in.nextLine().trim().split("\\s+");

            if (parts.length != count) {
                System.out.println(count == 1
                        ? "Digite um número."
                        : "Digite " + count + " números separados por espaço.");
                continue;
            }
            try {
                int[] numbers = new int[count];
                for (int i = 0; i < count; i++) {
                    numbers[i] = Integer.parseInt(parts[i]);
                }
                return numbers;
            } catch (NumberFormatException e) {
                System.out.println("Digite apenas números inteiros.");
            }
        }
    }

    private int readOption(String prompt, int min, int max) {
        while (true) {
            int value = readNumbers(prompt, 1)[0];
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Escolha um número entre " + min + " e " + max + ".");
        }
    }

    private boolean askYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = in.nextLine().trim().toLowerCase();
            if (answer.equals("s")) return true;
            if (answer.equals("n")) return false;
            System.out.println("Responda com s ou n.");
        }
    }
}