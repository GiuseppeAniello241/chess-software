package chess.domain;

public class IllegalMoveException extends ChessException {

    public IllegalMoveException(Move move) {
        super(ErrorCode.ILLEGAL_MOVE, "La jugada " + move.from() + "-" + move.to() + " no es válida");
    }
}
