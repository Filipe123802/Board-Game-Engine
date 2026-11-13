package config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import exceptions.InvalidConfigurationException;

public class GameLoader {
    //CONSTRUTOR
    private GameLoader() { }

    //MÉTODOS
    public static List<Path> listGames(Path folder) throws InvalidConfigurationException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.getFileName().toString().endsWith(".json")).sorted().collect(Collectors.toList());
        } catch (IOException e) {
            throw new InvalidConfigurationException("Não foi possível abrir a pasta " + folder + ".");
        }
    }

    public static GameConfig load(Path file) throws InvalidConfigurationException {
        JsonObject root = readRoot(file);

        String name = getString(root, "game");

        JsonObject board = getObject(root, "board");
        int rows = getInt(board, "rows");
        int columns = getInt(board, "columns");

        JsonObject players = getObject(root, "players");
        int count = getInt(players, "count");
        List<String> symbols = getStringList(players, "symbols");

        JsonObject rules = getObject(root, "rules");
        RuleConfig placement = readOptionalRule(rules, "placement");
        RuleConfig movement = readOptionalRule(rules, "movement");
        RuleConfig capture = readOptionalRule(rules, "capture");
        RuleConfig winCondition = readRule(rules, "winCondition");
        RuleConfig drawCondition = readRule(rules, "drawCondition");

        List<InitialPieceConfig> initialSetup = readInitialSetup(root);

        return new GameConfig(name, rows, columns, count, symbols, placement, movement, capture, winCondition, drawCondition, initialSetup);
    }

    private static JsonObject readRoot(Path file) throws InvalidConfigurationException {
        String fileName = file.getFileName().toString();
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (!element.isJsonObject()) {
                throw new InvalidConfigurationException("O arquivo " + fileName + " não contém um objeto JSON.");
            }
            return element.getAsJsonObject();
        } catch (IOException e) {
            throw new InvalidConfigurationException("Não foi possível ler o arquivo " + fileName + ".");
        } catch (JsonParseException e) {
            throw new InvalidConfigurationException("O arquivo " + fileName + " não é um JSON válido.");
        }
    }

    private static RuleConfig readRule(JsonObject rules, String field) throws InvalidConfigurationException {
        JsonObject rule = getObject(rules, field);
        return parseRuleObject(rule);
    }

    private static RuleConfig readOptionalRule(JsonObject rules, String field) throws InvalidConfigurationException {
        JsonElement elem = rules.get(field);
        if (elem == null || elem.isJsonNull()) {
            return null;
        }
        if (!elem.isJsonObject()) {
            throw new InvalidConfigurationException("A regra " + field + " deveria ser um objeto.");
        }
        return parseRuleObject(elem.getAsJsonObject());
    }

    private static RuleConfig parseRuleObject(JsonObject rule) throws InvalidConfigurationException {
        String type = getString(rule, "type");
        Map<String, Integer> params = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : rule.entrySet()) {
            if (!entry.getKey().equals("type")) {
                params.put(entry.getKey(), toInt(entry.getValue(), entry.getKey()));
            }
        }
        return new RuleConfig(type, params);
    }

    private static List<InitialPieceConfig> readInitialSetup(JsonObject root) throws InvalidConfigurationException {
        JsonElement elem = root.get("initialSetup");
        if (elem == null || elem.isJsonNull()) {
            return List.of();
        }
        if (!elem.isJsonArray()) {
            throw new InvalidConfigurationException("O campo initialSetup deve ser uma lista.");
        }

        JsonArray array = elem.getAsJsonArray();
        List<InitialPieceConfig> pieces = new ArrayList<>();

        for (JsonElement item : array) {
            if (!item.isJsonObject()) {
                throw new InvalidConfigurationException("Cada item de initialSetup deve ser um objeto.");
            }
            JsonObject pieceObj = item.getAsJsonObject();
            int player = getInt(pieceObj, "player");
            int row = getInt(pieceObj, "row");
            int col = getInt(pieceObj, "column");
            pieces.add(new InitialPieceConfig(player, row, col));
        }
        return pieces;
    }

    private static JsonElement require(JsonObject obj, String key) throws InvalidConfigurationException {
        JsonElement value = obj.get(key);
        if (value == null || value.isJsonNull()) {
            throw new InvalidConfigurationException("Campo obrigatório " + key + " não encontrado.");
        }
        return value;
    }

    private static JsonObject getObject(JsonObject obj, String key) throws InvalidConfigurationException {
        JsonElement value = require(obj, key);
        if (!value.isJsonObject()) {
            throw new InvalidConfigurationException("O campo " + key + " deveria ser um objeto.");
        }
        return value.getAsJsonObject();
    }

    private static String getString(JsonObject obj, String key) throws InvalidConfigurationException {
        JsonElement value = require(obj, key);
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
            throw new InvalidConfigurationException("O campo " + key + " deveria ser um texto.");
        }
        return value.getAsString();
    }

    private static int getInt(JsonObject obj, String key) throws InvalidConfigurationException {
        return toInt(require(obj, key), key);
    }

    private static int toInt(JsonElement value, String key) throws InvalidConfigurationException {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber() || value.getAsDouble() != Math.rint(value.getAsDouble())) {
            throw new InvalidConfigurationException("O campo " + key + " deveria ser um número inteiro.");
        }
        return value.getAsInt();
    }

    private static List<String> getStringList(JsonObject obj, String key) throws InvalidConfigurationException {
        JsonElement value = require(obj, key);
        if (!value.isJsonArray()) {
            throw new InvalidConfigurationException("O campo " + key + " deveria ser uma lista.");
        }
        List<String> list = new ArrayList<>();
        for (JsonElement item : value.getAsJsonArray()) {
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString() || item.getAsString().isBlank()) {
                throw new InvalidConfigurationException("Os itens de " + key + " deveriam ser textos não vazios.");
            }
            list.add(item.getAsString());
        }
        return list;
    }
}