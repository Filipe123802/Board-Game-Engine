package rules.conditions;

import engine.Board;
import engine.Player;
import engine.Position;

public final class AlignmentWinCondition implements WinCondition{
    //VARIÁVEIS
    private static final int[][] DIRECTIONS = {
        {0, 1}, {1, 0},
        {1, 1}, {1, -1}
    };
    private final int winLength;

    //CONSTRUTOR
    public AlignmentWinCondition(int winLength){
        if(winLength < 2){
            throw new IllegalArgumentException("É preciso alinhar pelo menos 2 para vencer.");
        }
        this.winLength = winLength;
    }

    //MÉTODOS
    private int countInDirection(Board board, Position start, int dRow, int dCol, Player owner){
        int count = 0;
        Position current = start.neighbor(dRow,dCol);

        while(board.isInside(current) && !board.isEmpty(current) && board.getPiece(current).getOwner() == owner){
            count++;
            current = current.neighbor(dRow,dCol);
        }
        return count;
    }   

    @Override
    public boolean hasWinner(Board board, Position lastMove, Player lastPlayer){
        Player owner = board.getPiece(lastMove).getOwner();

        for(int[] dir : DIRECTIONS){
            int total = 1 + countInDirection(board, lastMove, dir[0], dir[1], owner) + countInDirection(board, lastMove, -dir[0], -dir[1], owner);
            if(total >= winLength){
                return true;
            }
        }
        return false;
    }
}