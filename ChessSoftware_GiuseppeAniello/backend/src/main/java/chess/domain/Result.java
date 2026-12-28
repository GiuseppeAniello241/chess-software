package chess.domain;

public enum Result {
    WHITE_WINS, BLACK_WINS, DRAW;

    static Result winFor(Color color) {
        return color == Color.WHITE ? WHITE_WINS : BLACK_WINS;
    }
}
