package chess.domain;

import java.util.Map;
import java.util.Optional;

public class Position {

    private static final String INITIAL = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w - - 0 1";

    private final Map<Square, Piece> pieces;
    private final Color turn;

    // se copia el mapa para que la posición no cambie desde fuera
    Position(Map<Square, Piece> pieces, Color turn) {
        this.pieces = Map.copyOf(pieces);
        this.turn = turn;
    }

    public static Position initial() {
        return fromFen(INITIAL);
    }

    public static Position fromFen(String fen) {
        return Fen.parse(fen);
    }

    public String toFen() {
        return Fen.format(this);
    }

    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    boolean isEmpty(Square square) {
        return !pieces.containsKey(square);
    }

    boolean areRivals(Square one, Square other) {
        return !isEmpty(one) && !isEmpty(other) && pieces.get(one).color() != pieces.get(other).color();
    }

    public Color turn() {
        return turn;
    }
}
