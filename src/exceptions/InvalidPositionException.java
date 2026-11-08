package exceptions;

import engine.Position;

public class InvalidPositionException extends GameException{
    public InvalidPositionException(Position position){
        super("Posição " + position + " fora do tabuleiro");
    }
}