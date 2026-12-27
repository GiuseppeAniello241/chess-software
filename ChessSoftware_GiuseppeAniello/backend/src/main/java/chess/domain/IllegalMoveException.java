package chess.domain;

public class IllegalMoveException extends RuntimeException {

    public IllegalMoveException(Move move) {
        super("La jugada " + move.from() + "-" + move.to() + " no es válida");
    }
}
