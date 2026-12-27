package chess.domain;

public record Move(Square from, Square to) {

    public static Move of(String from, String to) {
        return new Move(Square.of(from), Square.of(to));
    }
}
