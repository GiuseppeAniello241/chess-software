package chess.domain;

public class ChessException extends RuntimeException {

    private final ErrorCode code;

    public ChessException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode code() {
        return code;
    }
}
