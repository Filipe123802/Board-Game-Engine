package config;

import java.util.Map;

import exceptions.InvalidConfigurationException;

public final class RuleConfig {
    //VARIÁVEIS
    private final String type;
    private final Map<String,Integer> params;

    //CONSTRUTOR
    public RuleConfig(String type, Map<String,Integer> params) throws InvalidConfigurationException {
        if (type == null || type.isBlank()) {
            throw new InvalidConfigurationException("Toda regra precisa de um type.");
        }
        this.type = type.trim().toUpperCase();
        this.params = (params == null) ? Map.of() : Map.copyOf(params);
    }

    //GETTERS
    public String getType() { return type; }

    //MÉTODOS
    public int getInt(String key) throws InvalidConfigurationException {
        Integer value = params.get(key);
        if (value == null) {
            throw new InvalidConfigurationException("A regra " + type + " precisa do parâmetro " + key + ".");
        }
        return value;
    }
}