package config;

import exceptions.InvalidConfigurationException;

public final class InitialPieceConfig {
    //VARIÁVEIS
    private final int playerIndex;
    private final int row;
    private final int col;

    //CONSTRUTOR
    public InitialPieceConfig(int playerIndex, int row, int col) throws InvalidConfigurationException {
        if (playerIndex < 0) {
            throw new InvalidConfigurationException("O índice do jogador na montagem inicial não pode ser negativo.");
        }
        if (row < 0 || col < 0) {
            throw new InvalidConfigurationException("Linha e coluna iniciais devem ser maiores ou iguais a zero.");
        }
        this.playerIndex = playerIndex;
        this.row = row;
        this.col = col;
    }

    //GETTERS
    public int getPlayerIndex() { return playerIndex; }
    public int getRow()         { return row; }
    public int getCol()         { return col; }
}