package rules.conditions;

import engine.Board;
import engine.Player;
import engine.Position;

public class ReachPositionWinCondition implements WinCondition {
    //VARIÁVEIS
    private String firstPlayerSymbol;

    //MÉTODOS
    @Override
    public boolean hasWinner(Board board, Position lastMove, Player lastPlayer) {
        if (firstPlayerSymbol == null) {
            firstPlayerSymbol = lastPlayer.getSymbol();
        }

        int row = lastMove.getRow();

        if (lastPlayer.getSymbol().equals(firstPlayerSymbol)) {
            return row == board.getRows() - 1;
        }
        return row == 0;
    }
}