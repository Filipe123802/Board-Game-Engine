package exceptions;

import engine.Position;

public class OccupiedPositionException extends GameException{
    public OccupiedPositionException(Position position){
        super("A posição " + position + " já está ocupada");
    }
}