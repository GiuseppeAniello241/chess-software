package chess.domain;

import java.util.Map;
import java.util.Optional;

public class Position {

    private final Map<Square, Piece> pieces;
    private final Color turn;

    // se copia el mapa para que la posición no cambie desde fuera
    Position(Map<Square, Piece> pieces, Color turn) {
        this.pieces = Map.copyOf(pieces);
        this.turn = turn;
    }

    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    public Color turn() {
        return turn;
    }
}
